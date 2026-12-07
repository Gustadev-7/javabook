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

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final Duration VALIDADE_TOKEN = Duration.ofHours(24);

    private final UsuarioRepository usuarios;
    private final AcessoUsuario acesso;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();
    private final SecureRandom aleatorio = new SecureRandom();

    public UsuarioController(UsuarioRepository usuarios, AcessoUsuario acesso) {
        this.usuarios = usuarios;
        this.acesso = acesso;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DadosUsuario cadastrar(@RequestBody DadosCadastro dados) {
        String nome = normalizarNome(dados.nome());
        String email = normalizarEmail(dados.email());
        validarDadosPessoais(nome, email);

        if (!senhaAceitavel(dados.senha())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres e no máximo 72 bytes em UTF-8.");
        }

        if (usuarios.existsByEmail(email)) {
            throw emailEmUso();
        }

        // O objeto recebe o hash. A resposta expõe só os dados públicos da conta.
        String senhaHash = senhas.encode(dados.senha());
        Usuario usuario = usuarios.save(new Usuario(nome, email, senhaHash));

        return dadosDoUsuario(usuario);
    }

    @PostMapping("/login")
    @Transactional
    public LoginResposta entrar(@RequestBody DadosLogin dados) {
        if (!senhaAceitavel(dados.senha())) {
            throw credenciaisInvalidas();
        }

        Usuario usuario = usuarios.findByEmail(normalizarEmail(dados.email()))
                .orElseThrow(this::credenciaisInvalidas);

        // BCrypt compara a senha digitada com o hash gravado no cadastro.
        if (!senhas.matches(dados.senha(), usuario.senhaHash())) {
            throw credenciaisInvalidas();
        }

        String token = gerarToken();
        Instant expiraEm = Instant.now().plus(VALIDADE_TOKEN);

        // O Postman recebe o token. O JPA grava o hash e o vencimento ao concluir a transação.
        usuario.registrarToken(acesso.calcularHashDoToken(token), expiraEm);

        return new LoginResposta(token, expiraEm);
    }

    @GetMapping("/me")
    public DadosUsuario consultarPerfil(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        return dadosDoUsuario(acesso.autenticar(autorizacao));
    }

    @PutMapping("/me")
    @Transactional
    public DadosUsuario atualizarPerfil(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosPerfil dados) {
        Usuario usuario = acesso.autenticar(autorizacao);
        String nome = normalizarNome(dados.nome());
        String email = normalizarEmail(dados.email());
        validarDadosPessoais(nome, email);

        if (!email.equals(usuario.getEmail()) && usuarios.existsByEmail(email)) {
            throw emailEmUso();
        }

        usuario.atualizarPerfil(nome, email);
        try {
            // O banco também verifica se outra requisição gravou esse e-mail ao mesmo tempo.
            usuarios.flush();
        } catch (DataIntegrityViolationException erro) {
            throw emailEmUso();
        }
        return dadosDoUsuario(usuario);
    }

    private DadosUsuario dadosDoUsuario(Usuario usuario) {
        return new DadosUsuario(
                usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel());
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);

        // Base64 transforma os bytes aleatórios em texto para o cabeçalho HTTP.
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizarNome(String nome) {
        return nome == null ? "" : nome.strip();
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    private void validarDadosPessoais(String nome, String email) {
        if (nome.isBlank() || !email.contains("@")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o nome e o e-mail.");
        }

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

    private ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
    }

    private ResponseStatusException emailEmUso() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse e-mail.");
    }

    public record DadosCadastro(String nome, String email, String senha) {
    }

    public record DadosLogin(String email, String senha) {
    }

    public record DadosPerfil(String nome, String email) {
    }

    public record DadosUsuario(Long id, String nome, String email, PapelUsuario papel) {
    }

    public record LoginResposta(String token, Instant expiraEm) {
    }
}
