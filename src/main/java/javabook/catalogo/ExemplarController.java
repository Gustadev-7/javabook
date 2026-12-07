package javabook.catalogo;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/livros/{livroId}/exemplares")
public class ExemplarController {

    private final LivroRepository livros;
    private final ExemplarRepository exemplares;
    private final AcessoUsuario acesso;

    public ExemplarController(LivroRepository livros, ExemplarRepository exemplares, AcessoUsuario acesso) {
        this.livros = livros;
        this.exemplares = exemplares;
        this.acesso = acesso;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Exemplar cadastrar(
            @PathVariable("livroId") Long livroId,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosExemplar dados) {
        acesso.exigirAdministrador(autorizacao);

        // O ID vem da URL. O código da nova cópia vem do JSON.
        Livro livro = livros.findParaCirculacaoById(livroId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));

        if (dados.codigo() == null || dados.codigo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o código do exemplar.");
        }

        String codigo = dados.codigo().strip();

        if (exemplares.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um exemplar com esse código.");
        }

        Exemplar exemplar = new Exemplar(codigo);

        // Liga os objetos em Java. Depois, o save grava o vínculo no H2.
        livro.adicionarExemplar(exemplar);
        return exemplares.save(exemplar);
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ConsultaExemplares consultar(@PathVariable("livroId") Long livroId) {
        Livro livro = buscarLivro(livroId);

        return new ConsultaExemplares(
                livro.contarExemplares(),
                livro.contarExemplaresDisponiveis(),
                livro.listarExemplares());
    }

    private Livro buscarLivro(Long livroId) {
        // O findById pode voltar vazio. Nesse caso, respondemos com 404.
        return livros.findById(livroId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));
    }

    public record DadosExemplar(String codigo) {
    }

    public record ConsultaExemplares(
            int quantidade,
            int disponiveis,
            List<Exemplar> exemplares) {
    }
}
