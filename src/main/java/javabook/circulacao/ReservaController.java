package javabook.circulacao;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/livros/{livroId}/reservas")
public class ReservaController {

    private final AcessoUsuario acesso;
    private final Circulacao circulacao;

    public ReservaController(AcessoUsuario acesso, Circulacao circulacao) {
        this.acesso = acesso;
        this.circulacao = circulacao;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaRegistrada reservar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @PathVariable("livroId") Long livroId) {
        Reserva reserva = circulacao.entrarNaFila(livroId, acesso.autenticar(autorizacao));
        return new ReservaRegistrada(reserva.getId(), livroId, reserva.getSituacao());
    }

    public record ReservaRegistrada(Long id, Long livroId, SituacaoReserva situacao) {
    }
}
