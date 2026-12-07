package javabook.catalogo;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repositorio;
    private final AcessoUsuario acesso;

    // O Spring entrega as dependências quando cria o controller.
    public LivroController(LivroRepository repositorio, AcessoUsuario acesso) {
        this.repositorio = repositorio;
        this.acesso = acesso;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosLivro dados) {
        acesso.exigirAdministrador(autorizacao);

        if (dados.titulo() == null || dados.titulo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o título do livro.");
        }

        if (dados.isbn() != null && repositorio.existsByIsbn(dados.isbn())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um livro com esse ISBN.");
        }

        Livro livro = new Livro(
                dados.titulo(), dados.autor(), dados.editora(),
                dados.anoPublicacao(), dados.isbn(), dados.sinopse(),
                dados.capaUrl(), dados.categoria());

        return repositorio.save(livro);
    }

    @GetMapping
    public List<Livro> buscarPorTitulo(@RequestParam("titulo") String titulo) {
        return repositorio.findByTituloContainingIgnoreCase(titulo);
    }

    // O record agrupa os campos que podem chegar no JSON do cadastro.
    public record DadosLivro(
            String titulo,
            String autor,
            String editora,
            Integer anoPublicacao,
            String isbn,
            String sinopse,
            String capaUrl,
            String categoria) {
    }
}
