package javabook.usuarios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcessoUsuario {

    private static final String PREFIXO_BEARER = "Bearer ";

    private final UsuarioRepository usuarios;

    public AcessoUsuario(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario autenticar(String autorizacao) {
        if (autorizacao == null || !autorizacao.regionMatches(
                true, 0, PREFIXO_BEARER, 0, PREFIXO_BEARER.length())) {
            throw tokenInvalido();
        }

        String token = autorizacao.substring(PREFIXO_BEARER.length()).strip();
        if (token.isEmpty()) {
            throw tokenInvalido();
        }

        // A busca usa o mesmo hash do login e exige um vencimento futuro.
        return usuarios.findByTokenHashAndTokenExpiraEmAfter(
                calcularHashDoToken(token), Instant.now()).orElseThrow(this::tokenInvalido);
    }

    public void exigirAdministrador(String autorizacao) {
        Usuario usuario = autenticar(autorizacao);
        if (usuario.getPapel() != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta operação exige o papel ADMIN.");
        }
    }

    public void exigirEquipe(String autorizacao) {
        PapelUsuario papel = autenticar(autorizacao).getPapel();
        if (papel != PapelUsuario.OPERADOR && papel != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta operação exige o papel OPERADOR ou ADMIN.");
        }
    }

    String calcularHashDoToken(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("SHA-256 indisponível no Java.", erro);
        }
    }

    private ResponseStatusException tokenInvalido() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token ausente, inválido ou vencido.");
    }
}
