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

// Controller dos pedidos que começam com /livros: cadastro (RF04) e busca (RF06).
// Não há classe de serviço no catálogo: as regras são simples e ficam aqui mesmo.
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

    // POST /livros — cadastra um livro. Só ADMIN (RF03). Responde 201 Created.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosLivro dados) {
        // Primeira linha: sem token dá 401, sem papel ADMIN dá 403.
        // Vem antes das validações, então quem não tem permissão não descobre nada sobre os dados.
        acesso.exigirAdministrador(autorizacao);

        // O título é o único campo obrigatório.
        if (dados.titulo() == null || dados.titulo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o título do livro.");
        }

        // O ISBN é opcional, mas, se vier, não pode repetir: erro 409.
        if (dados.isbn() != null && repositorio.existsByIsbn(dados.isbn())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um livro com esse ISBN.");
        }

        Livro livro = new Livro(
                dados.titulo(), dados.autor(), dados.editora(),
                dados.anoPublicacao(), dados.isbn(), dados.sinopse(),
                dados.capaUrl(), dados.categoria());

        // save() grava o livro novo e devolve o objeto com o ID gerado.
        // O Spring converte o Livro em JSON usando os getters.
        return repositorio.save(livro);
    }

    // GET /livros?titulo=... — busca pública por parte do título (RF06). Sem token.
    // @RequestParam lê o valor de "?titulo=" no endereço.
    @GetMapping
    public List<Livro> buscarPorTitulo(@RequestParam("titulo") String titulo) {
        return repositorio.findByTituloContainingIgnoreCase(titulo);
    }

    // O record agrupa os campos que podem chegar no JSON do cadastro.
    // Os nomes precisam ser iguais às chaves do JSON enviado pelo Postman.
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
