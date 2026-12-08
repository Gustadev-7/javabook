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

// Controller das cópias de um livro (RF04 e RF05).
// {livroId} no endereço é uma variável: em /livros/3/exemplares, livroId vale 3.
@RestController
@RequestMapping("/livros/{livroId}/exemplares")
public class ExemplarController {

    private final LivroRepository livros;
    private final ExemplarRepository exemplares;
    private final AcessoUsuario acesso;

    // Injeção de dependência: o Spring entrega os dois repositórios e o AcessoUsuario.
    public ExemplarController(LivroRepository livros, ExemplarRepository exemplares, AcessoUsuario acesso) {
        this.livros = livros;
        this.exemplares = exemplares;
        this.acesso = acesso;
    }

    // POST /livros/{livroId}/exemplares — cadastra uma cópia. Só ADMIN. Responde 201.
    // @Transactional: a ligação com o livro e a gravação acontecem juntas.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Exemplar cadastrar(
            @PathVariable("livroId") Long livroId,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosExemplar dados) {
        acesso.exigirAdministrador(autorizacao);

        // O ID vem da URL. O código da nova cópia vem do JSON.
        // Busca com trava: ninguém mexe neste livro até o cadastro terminar.
        Livro livro = livros.findParaCirculacaoById(livroId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado."));

        if (dados.codigo() == null || dados.codigo().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o código do exemplar.");
        }

        // strip() tira espaços das pontas: " JB-0001 " vira "JB-0001".
        String codigo = dados.codigo().strip();

        // Código repetido: erro 409.
        if (exemplares.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um exemplar com esse código.");
        }

        // A cópia nova começa DISPONIVEL (veja o construtor de Exemplar).
        Exemplar exemplar = new Exemplar(codigo);

        // Liga os objetos em Java. Depois, o save grava o vínculo no H2.
        livro.adicionarExemplar(exemplar);
        return exemplares.save(exemplar);
    }

    // GET /livros/{livroId}/exemplares — lista as cópias e as conta. Público.
    // readOnly = true avisa que nada vai ser gravado, o que deixa a consulta mais leve.
    @GetMapping
    @Transactional(readOnly = true)
    public ConsultaExemplares consultar(@PathVariable("livroId") Long livroId) {
        Livro livro = buscarLivro(livroId);

        // A quantidade do RF04 é calculada pelo próprio Livro, contando a lista.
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

    // Corpo do POST: só o código da cópia, como { "codigo": "JB-0001" }.
    public record DadosExemplar(String codigo) {
    }

    // Resposta do GET: total de cópias, quantas estão disponíveis e a lista delas.
    public record ConsultaExemplares(
            int quantidade,
            int disponiveis,
            List<Exemplar> exemplares) {
    }
}
