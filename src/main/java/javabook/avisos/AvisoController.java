package javabook.avisos;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/avisos")
public class AvisoController {

    private final AcessoUsuario acesso;
    private final Avisos avisos;

    public AvisoController(AcessoUsuario acesso, Avisos avisos) {
        this.acesso = acesso;
        this.avisos = avisos;
    }

    @GetMapping("/me")
    public List<Aviso> consultar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        Long usuarioId = acesso.autenticar(autorizacao).getId();
        return avisos.listarPara(usuarioId);
    }
}
