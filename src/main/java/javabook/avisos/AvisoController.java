package javabook.avisos;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javabook.usuarios.AcessoUsuario;

// Controller do painel de avisos (RF12).
@RestController
@RequestMapping("/avisos")
public class AvisoController {

    private final AcessoUsuario acesso;
    private final Avisos avisos;

    public AvisoController(AcessoUsuario acesso, Avisos avisos) {
        this.acesso = acesso;
        this.avisos = avisos;
    }

    // GET /avisos/me — avisos do dono do token.
    // Não consulta o banco: lê a última lista que o agendador deixou pronta.
    @GetMapping("/me")
    public List<Aviso> consultar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        Long usuarioId = acesso.autenticar(autorizacao).getId();
        return avisos.listarPara(usuarioId);
    }
}
