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

@Service
public class Circulacao {

    private static final int PRAZO_EMPRESTIMO_DIAS = 7;
    private static final List<SituacaoReserva> RESERVAS_PENDENTES =
            List.of(SituacaoReserva.AGUARDANDO, SituacaoReserva.AGUARDANDO_RETIRADA);

    private final LivroRepository livros;
    private final UsuarioRepository usuarios;
    private final ExemplarRepository exemplares;
    private final EmprestimoRepository emprestimos;
    private final ReservaRepository reservas;

    public Circulacao(LivroRepository livros, UsuarioRepository usuarios,
            ExemplarRepository exemplares, EmprestimoRepository emprestimos, ReservaRepository reservas) {
        this.livros = livros;
        this.usuarios = usuarios;
        this.exemplares = exemplares;
        this.emprestimos = emprestimos;
        this.reservas = reservas;
    }

    @Transactional
    public Reserva entrarNaFila(Long livroId, Usuario leitor) {
        if (leitor.getPapel() != PapelUsuario.LEITOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas leitores entram na fila.");
        }

        Livro livro = bloquearLivro(livroId);
        if (livro.contarExemplares() == 0 || livro.contarExemplaresDisponiveis() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A fila exige um livro com exemplares e nenhuma cópia disponível.");
        }
        if (reservas.existsByUsuarioIdAndLivroIdAndSituacaoIn(leitor.getId(), livroId, RESERVAS_PENDENTES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma reserva pendente para este livro.");
        }

        return reservas.save(new Reserva(leitor, livro));
    }

    @Transactional
    public Emprestimo registrarRetirada(Long usuarioId, String codigoExemplar) {
        if (usuarioId == null || usuarioId <= 0 || codigoExemplar == null || codigoExemplar.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o ID do leitor e o código do exemplar.");
        }

        Usuario leitor = usuarios.findById(usuarioId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        if (leitor.getPapel() != PapelUsuario.LEITOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O empréstimo deve ser registrado para uma conta de leitor.");
        }

        String codigo = codigoExemplar.strip();
        Long livroId = exemplares.buscarLivroIdPorCodigo(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplar não encontrado."));
        bloquearLivro(livroId);

        Exemplar exemplar = exemplares.findByCodigo(codigo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplar não encontrado."));
        try {
            emprestarCopia(exemplar, leitor);
        } catch (ExemplarIndisponivelException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, erro.getMessage(), erro);
        }

        // O Hibernate grava a nova situação do exemplar na mesma transação do empréstimo.
        LocalDate dataRetirada = LocalDate.now();
        LocalDate dataPrevistaDevolucao = dataRetirada.plusDays(PRAZO_EMPRESTIMO_DIAS);
        return emprestimos.save(new Emprestimo(leitor, exemplar, dataRetirada, dataPrevistaDevolucao));
    }

    @Transactional
    public Emprestimo registrarDevolucao(Long emprestimoId) {
        Long livroId = emprestimos.buscarLivroId(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        bloquearLivro(livroId);

        Emprestimo emprestimo = emprestimos.findById(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));

        if (emprestimo.getDataDevolucao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O empréstimo já foi devolvido.");
        }

        Exemplar exemplar = emprestimo.getExemplar();
        try {
            exemplar.devolver();
        } catch (ExemplarNaoEmprestadoException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, erro.getMessage(), erro);
        }

        // Se alguém estiver esperando, a cópia sai da devolução já separada para essa pessoa.
        reservas.findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc(livroId, SituacaoReserva.AGUARDANDO)
                .ifPresent(reserva -> reserva.separarExemplar(exemplar));

        emprestimo.registrarDevolucao(LocalDate.now());
        return emprestimo;
    }

    @Transactional
    public Emprestimo renovar(Long emprestimoId, Long usuarioId) {
        Long livroId = emprestimos.buscarLivroIdDoUsuario(emprestimoId, usuarioId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        bloquearLivro(livroId);

        Emprestimo emprestimo = emprestimos.findById(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));
        if (emprestimo.getDataDevolucao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O empréstimo já foi devolvido.");
        }
        if (reservas.existsByLivroIdAndSituacaoIn(livroId, RESERVAS_PENDENTES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O livro tem reservas pendentes.");
        }

        emprestimo.renovar(PRAZO_EMPRESTIMO_DIAS);
        return emprestimo;
    }

    public List<Emprestimo> listarHistorico(Long usuarioId) {
        Deque<Emprestimo> pilha = new ArrayDeque<>();
        // A consulta vem do mais antigo ao mais recente. Cada push coloca o próximo no topo.
        emprestimos.findByUsuarioIdOrderByDataRetiradaAscIdAsc(usuarioId).forEach(pilha::push);
        return List.copyOf(pilha);
    }

    private void emprestarCopia(Exemplar exemplar, Usuario leitor) {
        if (exemplar.getSituacao() != SituacaoExemplar.RESERVADO) {
            exemplar.emprestar();
            return;
        }

        Reserva reserva = reservas.findByExemplarIdAndSituacao(
                        exemplar.getId(), SituacaoReserva.AGUARDANDO_RETIRADA)
                .orElseThrow(ExemplarIndisponivelException::new);
        if (!reserva.getUsuario().getId().equals(leitor.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A cópia foi reservada para outro leitor.");
        }
        exemplar.emprestarReservado();
        reserva.atender();
    }

    private Livro bloquearLivro(Long livroId) {
        return livros.findParaCirculacaoById(livroId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));
    }
}
