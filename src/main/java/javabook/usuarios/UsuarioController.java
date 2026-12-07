package javabook.usuarios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
    private static final String PREFIXO_BEARER = "Bearer ";

    private final UsuarioRepository usuarios;
    private final BCryptPasswordEncoder senhas = new BCryptPasswordEncoder();
    private final SecureRandom aleatorio = new SecureRandom();

    public UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DadosUsuario cadastrar(@RequestBody DadosCadastro dados) {
        String nome = dados.nome() == null ? "" : dados.nome().strip();
        String email = normalizarEmail(dados.email());

        if (nome.isBlank() || !email.contains("@")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe o nome e o e-mail.");
        }

        // Valida o texto que será gravado, já sem os espaços nas pontas.
        if (nome.length() > 255 || email.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nome e e-mail devem ter até 255 caracteres.");
        }

        if (!senhaAceitavel(dados.senha())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter pelo menos 8 caracteres e no máximo 72 bytes em UTF-8.");
        }

        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um usuário com esse e-mail.");
        }

        // O objeto recebe o hash. A resposta expõe só os dados públicos da conta.
        String senhaHash = senhas.encode(dados.senha());
        Usuario usuario = usuarios.save(new Usuario(nome, email, senhaHash));

        return dadosDoUsuario(usuario);
    }

    @PostMapping("/login")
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

        // O Postman recebe o token. O banco recebe o hash e o vencimento.
        usuario.registrarToken(calcularHashDoToken(token), expiraEm);
        usuarios.save(usuario);

        return new LoginResposta(token, expiraEm);
    }

    @GetMapping("/me")
    public DadosUsuario consultarPerfil(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        // O cabeçalho fica opcional para que a rota devolva 401 quando ele faltar.
        if (autorizacao == null || !autorizacao.regionMatches(
                true, 0, PREFIXO_BEARER, 0, PREFIXO_BEARER.length())) {
            throw tokenInvalido();
        }

        String token = autorizacao.substring(PREFIXO_BEARER.length()).strip();
        if (token.isEmpty()) {
            throw tokenInvalido();
        }

        // A busca usa o mesmo hash do login e exige um vencimento futuro.
        Usuario usuario = usuarios.findByTokenHashAndTokenExpiraEmAfter(
                calcularHashDoToken(token), Instant.now()).orElseThrow(this::tokenInvalido);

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

    private String calcularHashDoToken(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("SHA-256 indisponível no Java.", erro);
        }
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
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

    private ResponseStatusException tokenInvalido() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token ausente, inválido ou vencido.");
    }

    public record DadosCadastro(String nome, String email, String senha) {
    }

    public record DadosLogin(String email, String senha) {
    }

    public record DadosUsuario(Long id, String nome, String email, PapelUsuario papel) {
    }

    public record LoginResposta(String token, Instant expiraEm) {
    }
}
