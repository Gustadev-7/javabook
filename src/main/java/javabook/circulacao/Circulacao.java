package javabook.circulacao;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javabook.catalogo.Exemplar;
import javabook.catalogo.ExemplarIndisponivelException;
import javabook.catalogo.ExemplarNaoEmprestadoException;
import javabook.catalogo.ExemplarRepository;
import javabook.catalogo.Livro;
import javabook.catalogo.LivroRepository;
import javabook.catalogo.SituacaoExemplar;
import javabook.usuarios.PapelUsuario;
import javabook.usuarios.Usuario;
import javabook.usuarios.UsuarioRepository;

// Serviço com as regras da circulação: fila de reservas, retirada, devolução,
// renovação e histórico (RF02, RF07 a RF11).
// Cada operação mexe em várias entidades ao mesmo tempo (livro, cópia, empréstimo,
// reserva), por isso as regras ficam aqui e não nos controllers.
@Service
public class Circulacao {

    // Prazo do empréstimo e de cada renovação, em dias corridos.
    private static final int PRAZO_EMPRESTIMO_DIAS = 7;
    // Situações que contam como "alguém ainda está esperando este livro".
    // List.of cria uma lista que não pode ser alterada.
    private static final List<SituacaoReserva> RESERVAS_PENDENTES =
            List.of(SituacaoReserva.AGUARDANDO, SituacaoReserva.AGUARDANDO_RETIRADA);

    private final LivroRepository livros;
    private final UsuarioRepository usuarios;
    private final ExemplarRepository exemplares;
    private final EmprestimoRepository emprestimos;
    private final ReservaRepository reservas;

    // Injeção de dependência: o Spring entrega os cinco repositórios.
    public Circulacao(LivroRepository livros, UsuarioRepository usuarios,
            ExemplarRepository exemplares, EmprestimoRepository emprestimos, ReservaRepository reservas) {
        this.livros = livros;
        this.usuarios = usuarios;
        this.exemplares = exemplares;
        this.emprestimos = emprestimos;
        this.reservas = reservas;
    }

    // Coloca o leitor na fila de espera de um livro (RF08).
    // @Transactional: tudo no banco acontece junto, e a trava do livro dura até o fim.
    @Transactional
    public Reserva entrarNaFila(Long livroId, Usuario leitor) {
        // Equipe não reserva livro: 403.
        if (leitor.getPapel() != PapelUsuario.LEITOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas leitores entram na fila.");
        }

        // Trava o livro: nenhuma outra operação neste livro acontece ao mesmo tempo.
        Livro livro = bloquearLivro(livroId);
        // Só faz sentido esperar se o livro tem cópias e todas estão ocupadas.
        // Se houver cópia disponível, basta pedir o empréstimo.
        if (livro.contarExemplares() == 0 || livro.contarExemplaresDisponiveis() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A fila exige um livro com exemplares e nenhuma cópia disponível.");
        }
        // Um lugar por leitor em cada fila.
        if (reservas.existsByUsuarioIdAndLivroIdAndSituacaoIn(leitor.getId(), livroId, RESERVAS_PENDENTES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma reserva pendente para este livro.");
        }

        // A reserva nova começa AGUARDANDO, com a data e hora de agora (sua posição na fila).
        return reservas.save(new Reserva(leitor, livro));
    }

    // Registra que um leitor levou uma cópia (RF07). Prazo de 7 dias.
    @Transactional
    public Emprestimo registrarRetirada(Long usuarioId, String codigoExemplar) {
        // Dados faltando ou inválidos: 400.
        if (usuarioId == null || usuarioId <= 0 || codigoExemplar == null || codigoExemplar.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o ID do leitor e o código do exemplar.");
        }

        Usuario leitor = usuarios.findById(usuarioId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        // Empréstimo só para contas de leitor.
        if (leitor.getPapel() != PapelUsuario.LEITOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O empréstimo deve ser registrado para uma conta de leitor.");
        }

        String codigo = codigoExemplar.strip();
        // Primeiro descobre de qual livro é a cópia, para travar esse livro...
        Long livroId = exemplares.buscarLivroIdPorCodigo(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplar não encontrado."));
        bloquearLivro(livroId);

        // ...e só depois da trava lê a cópia. Assim a situação lida já é a mais recente.
        Exemplar exemplar = exemplares.findByCodigo(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplar não encontrado."));
        try {
            emprestarCopia(exemplar, leitor);
        } catch (ExemplarIndisponivelException erro) {
            // A exceção do domínio vira uma resposta HTTP 409, com a mesma mensagem.
            throw new ResponseStatusException(HttpStatus.CONFLICT, erro.getMessage(), erro);
        }

        // O Hibernate grava a nova situação do exemplar na mesma transação do empréstimo.
        LocalDate dataRetirada = LocalDate.now();
        LocalDate dataPrevistaDevolucao = dataRetirada.plusDays(PRAZO_EMPRESTIMO_DIAS);
        return emprestimos.save(new Emprestimo(leitor, exemplar, dataRetirada, dataPrevistaDevolucao));
    }

    // Registra a devolução (RF10), calcula a multa (RF11) e passa a cópia para a fila.
    // Não chama save(): o Hibernate grava as mudanças sozinho no fim (dirty checking).
    @Transactional
    public Emprestimo registrarDevolucao(Long emprestimoId) {
        Long livroId = emprestimos.buscarLivroId(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        bloquearLivro(livroId);

        Emprestimo emprestimo = emprestimos.findById(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));

        // Data de devolução preenchida = o livro já voltou.
        if (emprestimo.getDataDevolucao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O empréstimo já foi devolvido.");
        }

        Exemplar exemplar = emprestimo.getExemplar();
        try {
            // EMPRESTADO → DISPONIVEL.
            exemplar.devolver();
        } catch (ExemplarNaoEmprestadoException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, erro.getMessage(), erro);
        }

        // Se alguém estiver esperando, a cópia sai da devolução já separada para essa pessoa.
        // ifPresent: só executa se a busca encontrou uma reserva.
        // reserva -> reserva.separarExemplar(exemplar) é uma lambda (uma função curta).
        reservas.findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc(livroId, SituacaoReserva.AGUARDANDO)
                .ifPresent(reserva -> reserva.separarExemplar(exemplar));

        // Grava a data de hoje e calcula a multa.
        emprestimo.registrarDevolucao(LocalDate.now());
        return emprestimo;
    }

    // Adia o vencimento em 7 dias (RF09), se ninguém estiver esperando o livro.
    @Transactional
    public Emprestimo renovar(Long emprestimoId, Long usuarioId) {
        // Só encontra o empréstimo se ele for deste usuário. De outra pessoa: 404.
        Long livroId = emprestimos.buscarLivroIdDoUsuario(emprestimoId, usuarioId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        bloquearLivro(livroId);

        Emprestimo emprestimo = emprestimos.findById(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        if (emprestimo.getDataDevolucao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O empréstimo já foi devolvido.");
        }
        // Com gente na fila, o livro precisa voltar: não renova.
        if (reservas.existsByLivroIdAndSituacaoIn(livroId, RESERVAS_PENDENTES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O livro tem reservas pendentes.");
        }

        emprestimo.renovar(PRAZO_EMPRESTIMO_DIAS);
        return emprestimo;
    }

    // Histórico do leitor (RF02), do mais recente ao mais antigo.
    public List<Emprestimo> listarHistorico(Long usuarioId) {
        // Deque usado como PILHA: push coloca no topo, e quem está no topo sai primeiro.
        Deque<Emprestimo> pilha = new ArrayDeque<>();
        // A consulta vem do mais antigo ao mais recente. Cada push coloca o próximo no topo.
        // pilha::push é uma referência ao método push: chama push para cada empréstimo.
        emprestimos.findByUsuarioIdOrderByDataRetiradaAscIdAsc(usuarioId).forEach(pilha::push);
        // Copiar a pilha para uma lista mantém a ordem do topo para a base: o mais recente primeiro.
        return List.copyOf(pilha);
    }

    // Empresta a cópia, tratando o caso de ela estar separada para alguém da fila.
    private void emprestarCopia(Exemplar exemplar, Usuario leitor) {
        // Caso comum: cópia não reservada. emprestar() confere se está DISPONIVEL.
        if (exemplar.getSituacao() != SituacaoExemplar.RESERVADO) {
            exemplar.emprestar();
            return;
        }

        // Cópia separada: encontra a reserva que está esperando por ela.
        // ExemplarIndisponivelException::new é uma referência ao construtor da exceção:
        // se não houver reserva, cria e lança essa exceção.
        Reserva reserva = reservas.findByExemplarIdAndSituacao(
                        exemplar.getId(), SituacaoReserva.AGUARDANDO_RETIRADA)
                .orElseThrow(ExemplarIndisponivelException::new);
        // Só o leitor da vez pode levar. equals compara o valor dos IDs; == compararia
        // se são o mesmo objeto na memória, o que não serve para Long.
        if (!reserva.getUsuario().getId().equals(leitor.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A cópia foi reservada para outro leitor.");
        }
        // RESERVADO → EMPRESTADO, e a reserva vira ATENDIDA.
        exemplar.emprestarReservado();
        reserva.atender();
    }

    // Busca o livro travando a linha dele no banco até a transação terminar.
    // Toda operação que muda a disponibilidade de um livro começa por aqui, para que
    // dois pedidos simultâneos não emprestem a mesma cópia nem embaralhem a fila.
    private Livro bloquearLivro(Long livroId) {
        return livros.findParaCirculacaoById(livroId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));
    }
}
