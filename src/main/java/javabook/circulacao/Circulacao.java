package javabook.circulacao;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javabook.catalogo.Exemplar;
import javabook.catalogo.ExemplarIndisponivelException;
import javabook.catalogo.ExemplarNaoEmprestadoException;
import javabook.catalogo.ExemplarRepository;
import javabook.usuarios.PapelUsuario;
import javabook.usuarios.Usuario;
import javabook.usuarios.UsuarioRepository;

@Service
public class Circulacao {

    private static final int PRAZO_EMPRESTIMO_DIAS = 7;

    private final UsuarioRepository usuarios;
    private final ExemplarRepository exemplares;
    private final EmprestimoRepository emprestimos;

    public Circulacao(UsuarioRepository usuarios, ExemplarRepository exemplares,
            EmprestimoRepository emprestimos) {
        this.usuarios = usuarios;
        this.exemplares = exemplares;
        this.emprestimos = emprestimos;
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

        Exemplar exemplar = exemplares.findByCodigo(codigoExemplar.strip()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Exemplar não encontrado."));
        try {
            exemplar.emprestar();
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
        Emprestimo emprestimo = emprestimos.findParaDevolucaoById(emprestimoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo não encontrado."));

        if (emprestimo.getDataDevolucao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O empréstimo já foi devolvido.");
        }

        try {
            emprestimo.getExemplar().devolver();
        } catch (ExemplarNaoEmprestadoException erro) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, erro.getMessage(), erro);
        }

        // O JPA grava a disponibilidade da cópia e os dados da devolução juntos.
        emprestimo.registrarDevolucao(LocalDate.now());
        return emprestimo;
    }
}
