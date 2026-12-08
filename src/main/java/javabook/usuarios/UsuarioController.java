package javabook.usuarios;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Controller: recebe os pedidos HTTP do Postman que começam com /usuarios.
// Cuida do cadastro e do login (RF01) e do próprio perfil (RF02).
// @RestController faz cada método devolver JSON em vez de uma página.
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    // static final: uma constante, igual para todos os objetos da classe.
    private static final Duration VALIDADE_TOKEN = Duration.ofHours(24);

    private final UsuarioRepository usuarios;
    private final AcessoUsuario acesso;
    // BCrypt transforma a senha em hash no cadastro e compara no login.
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();
    // Gerador de números aleatórios próprio para segurança, usado no token.
    private final SecureRandom aleatorio = new SecureRandom();

    // Injeção de dependência: o Spring entrega o repositório e o AcessoUsuario prontos.
    public UsuarioController(UsuarioRepository usuarios, AcessoUsuario acesso) {
        this.usuarios = usuarios;
        this.acesso = acesso;
    }

    // POST /usuarios — cadastro público (RF01). Responde 201 Created.
    // @RequestBody converte o JSON do pedido no record DadosCadastro.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DadosUsuario cadastrar(@RequestBody DadosCadastro dados) {
        // Tira espaços das pontas e deixa o e-mail em minúsculas.
        String nome = normalizarNome(dados.nome());
        String email = normalizarEmail(dados.email());
        // Nome vazio ou e-mail sem @: erro 400.
        validarDadosPessoais(nome, email);

        if (!senhaAceitavel(dados.senha())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres e no máximo 72 bytes em UTF-8.");
        }

        // E-mail já cadastrado: erro 409 (conflito).
        if (usuarios.existsByEmail(email)) {
            throw emailEmUso();
        }

        // O objeto recebe o hash. A resposta expõe só os dados públicos da conta.
        String senhaHash = senhas.encode(dados.senha());
        // save() grava o usuário novo e devolve o objeto já com o ID gerado pelo banco.
        Usuario usuario = usuarios.save(new Usuario(nome, email, senhaHash));

        return dadosDoUsuario(usuario);
    }

    // POST /usuarios/login — confere e-mail e senha e devolve um token novo (RF01).
    // @Transactional: a gravação do token acontece no fim do método, sem chamar save().
    @PostMapping("/login")
    @Transactional
    public LoginResposta entrar(@RequestBody DadosLogin dados) {
        // Senha com formato impossível nem chega a ser comparada.
        if (!senhaAceitavel(dados.senha())) {
            throw credenciaisInvalidas();
        }

        // E-mail não encontrado: mesmo erro 401 da senha errada.
        // Assim, quem tenta adivinhar não descobre quais e-mails existem.
        Usuario usuario = usuarios.findByEmail(normalizarEmail(dados.email()))
                .orElseThrow(this::credenciaisInvalidas);

        // BCrypt compara a senha digitada com o hash gravado no cadastro.
        if (!senhas.matches(dados.senha(), usuario.senhaHash())) {
            throw credenciaisInvalidas();
        }

        // Sorteia o token e calcula quando ele vence (agora + 24 horas).
        String token = gerarToken();
        Instant expiraEm = Instant.now().plus(VALIDADE_TOKEN);

        // O Postman recebe o token. O JPA grava o hash e o vencimento ao concluir a transação.
        usuario.registrarToken(acesso.calcularHashDoToken(token), expiraEm);

        return new LoginResposta(token, expiraEm);
    }

    // GET /usuarios/me — mostra o perfil do dono do token (RF02).
    // "me" (eu): o usuário vem do token, então ninguém vê o perfil de outra pessoa.
    // @RequestHeader lê o cabeçalho Authorization. required = false deixa o
    // AcessoUsuario responder 401 com a nossa mensagem quando ele não vem.
    @GetMapping("/me")
    public DadosUsuario consultarPerfil(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        return dadosDoUsuario(acesso.autenticar(autorizacao));
    }

    // PUT /usuarios/me — altera nome e e-mail do dono do token (RF02).
    @PutMapping("/me")
    @Transactional
    public DadosUsuario atualizarPerfil(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosPerfil dados) {
        Usuario usuario = acesso.autenticar(autorizacao);
        String nome = normalizarNome(dados.nome());
        String email = normalizarEmail(dados.email());
        validarDadosPessoais(nome, email);

        // Só é conflito se o e-mail mudou E já pertence a outra conta.
        // Manter o próprio e-mail é permitido.
        if (!email.equals(usuario.getEmail()) && usuarios.existsByEmail(email)) {
            throw emailEmUso();
        }

        usuario.atualizarPerfil(nome, email);
        try {
            // O banco também verifica se outra requisição gravou esse e-mail ao mesmo tempo.
            // flush() manda a mudança ao banco agora, para o erro acontecer aqui dentro do try.
            usuarios.flush();
        } catch (DataIntegrityViolationException erro) {
            // O banco recusou por causa do unique do e-mail: responde 409.
            throw emailEmUso();
        }
        return dadosDoUsuario(usuario);
    }

    // Monta a resposta só com os dados públicos. Nunca inclui senha nem token.
    private DadosUsuario dadosDoUsuario(Usuario usuario) {
        return new DadosUsuario(
                usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel());
    }

    private String gerarToken() {
        // Vetor de 32 bytes preenchido com valores aleatórios.
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);

        // Base64 transforma os bytes aleatórios em texto para o cabeçalho HTTP.
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Operador ternário: se o nome for null, usa "", senão tira os espaços das pontas.
    private String normalizarNome(String nome) {
        return nome == null ? "" : nome.strip();
    }

    // Locale.ROOT deixa a conversão para minúsculas igual em qualquer computador.
    private String normalizarEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    // Regras comuns ao cadastro e à atualização do perfil. Qualquer falha: erro 400.
    private void validarDadosPessoais(String nome, String email) {
        if (nome.isBlank() || !email.contains("@")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o nome e o e-mail.");
        }

        // 255 é o tamanho padrão das colunas de texto no banco.
        if (nome.length() > 255 || email.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nome e e-mail devem ter até 255 caracteres.");
        }
    }

    private boolean senhaAceitavel(String senha) {
        // O limite do BCrypt é em bytes. Letras acentuadas podem ocupar mais de um.
        return senha != null
                && senha.length() >= 8
                && senha.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Erro 401 do login. A mensagem não diz se o erro foi no e-mail ou na senha.
    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }

    private ResponseStatusException emailEmUso() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse e-mail.");
    }

    // Records: classes curtas só para carregar dados. O Java cria sozinho o construtor
    // e os métodos de leitura (dados.nome(), dados.email()...).
    // Os três primeiros representam o JSON que chega; os dois últimos, o JSON que sai.

    // Corpo do POST /usuarios.
    public record DadosCadastro(String nome, String email, String senha) {
    }

    // Corpo do POST /usuarios/login.
    public record DadosLogin(String email, String senha) {
    }

    // Corpo do PUT /usuarios/me.
    public record DadosPerfil(String nome, String email) {
    }

    // Resposta com os dados públicos da conta.
    public record DadosUsuario(Long id, String nome, String email, PapelUsuario papel) {
    }

    // Resposta do login: o token e quando ele vence.
    public record LoginResposta(String token, Instant expiraEm) {
    }
}
