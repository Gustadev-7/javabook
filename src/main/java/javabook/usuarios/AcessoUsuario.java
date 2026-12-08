package javabook.usuarios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Serviço que responde a duas perguntas em todas as rotas protegidas:
// "quem é você?" (autenticação, erro 401) e "você pode fazer isso?" (autorização, erro 403).
// @Service faz o Spring criar um objeto desta classe e entregá-lo aos controllers que pedirem.
@Service
public class AcessoUsuario {

    // O cabeçalho chega no formato "Authorization: Bearer <token>".
    private static final String PREFIXO_BEARER = "Bearer ";

    private final UsuarioRepository usuarios;

    // Injeção de dependência: o Spring entrega o repositório pronto.
    public AcessoUsuario(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    // Descobre o usuário dono do token. Se não conseguir, lança um erro 401.
    public Usuario autenticar(String autorizacao) {
        // Recusa se o cabeçalho não veio ou não começa com "Bearer ".
        // regionMatches com true compara sem diferenciar maiúsculas ("bearer" também vale).
        if (autorizacao == null || !autorizacao.regionMatches(
                true, 0, PREFIXO_BEARER, 0, PREFIXO_BEARER.length())) {
            throw tokenInvalido();
        }

        // Tira o "Bearer " do começo e os espaços das pontas, sobrando só o token.
        String token = autorizacao.substring(PREFIXO_BEARER.length()).strip();
        if (token.isEmpty()) {
            throw tokenInvalido();
        }

        // A busca usa o mesmo hash do login e exige um vencimento futuro.
        // orElseThrow: se a busca voltar vazia, lança o erro 401.
        return usuarios.findByTokenHashAndTokenExpiraEmAfter(
                calcularHashDoToken(token), Instant.now()).orElseThrow(this::tokenInvalido);
    }

    // Usado no cadastro do catálogo e nos relatórios: só ADMIN passa.
    public void exigirAdministrador(String autorizacao) {
        // Primeiro autentica (pode dar 401)...
        Usuario usuario = autenticar(autorizacao);
        // ...depois confere o papel (pode dar 403).
        if (usuario.getPapel() != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta operação exige o papel ADMIN.");
        }
    }

    // Usado na retirada e na devolução: OPERADOR ou ADMIN passam, LEITOR não.
    public void exigirEquipe(String autorizacao) {
        PapelUsuario papel = autenticar(autorizacao).getPapel();
        if (papel != PapelUsuario.OPERADOR && papel != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta operação exige o papel OPERADOR ou ADMIN.");
        }
    }

    // Transforma o token num hash SHA-256 em texto hexadecimal (64 caracteres).
    // O login guarda este hash; a autenticação calcula de novo e compara.
    // Sem "public": só o pacote usuarios usa este método.
    String calcularHashDoToken(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            // Converte o texto em bytes e calcula o hash (um vetor de 32 bytes).
            byte[] hash = sha256.digest(token.getBytes(StandardCharsets.UTF_8));
            // Converte os bytes em texto, como "3f9a...", para gravar no banco.
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException erro) {
            // Exceção checked: o Java obriga a tratar. Na prática nunca acontece,
            // porque todo Java vem com SHA-256. Se acontecer, o Postman recebe um erro 500.
            throw new IllegalStateException("SHA-256 indisponível no Java.", erro);
        }
    }

    // Cria o erro 401 usado em todos os casos de token ruim.
    // A mesma mensagem para todos os casos não revela qual foi o problema.
    private ResponseStatusException tokenInvalido() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token ausente, inválido ou vencido.");
    }
}
