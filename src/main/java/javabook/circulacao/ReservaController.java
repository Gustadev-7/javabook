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

// Controller da fila de reservas de um livro (RF08).
// O endereço fica "dentro" do livro: /livros/3/reservas é a fila do livro 3.
@RestController
@RequestMapping("/livros/{livroId}/reservas")
public class ReservaController {

    private final AcessoUsuario acesso;
    private final Circulacao circulacao;

    public ReservaController(AcessoUsuario acesso, Circulacao circulacao) {
        this.acesso = acesso;
        this.circulacao = circulacao;
    }

    // POST /livros/{livroId}/reservas — o leitor do token entra na fila. Responde 201.
    // Não tem corpo: o livro vem do endereço e o leitor vem do token.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaRegistrada reservar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @PathVariable("livroId") Long livroId) {
        // autenticar() descobre o usuário (ou dá 401). As regras da fila ficam na Circulacao.
        Reserva reserva = circulacao.entrarNaFila(livroId, acesso.autenticar(autorizacao));
        return new ReservaRegistrada(reserva.getId(), livroId, reserva.getSituacao());
    }

    // Resposta: o número da reserva, o livro e a situação (AGUARDANDO).
    public record ReservaRegistrada(Long id, Long livroId, SituacaoReserva situacao) {
    }
}
