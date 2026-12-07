package javabook.circulacao;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final AcessoUsuario acesso;
    private final Circulacao circulacao;

    public EmprestimoController(AcessoUsuario acesso, Circulacao circulacao) {
        this.acesso = acesso;
        this.circulacao = circulacao;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RetiradaRegistrada registrarRetirada(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosRetirada dados) {
        acesso.exigirEquipe(autorizacao);
        Emprestimo emprestimo = circulacao.registrarRetirada(dados.usuarioId(), dados.codigoExemplar());

        return new RetiradaRegistrada(
                emprestimo.getId(),
                emprestimo.getUsuario().getId(),
                emprestimo.getExemplar().getCodigo(),
                emprestimo.getDataRetirada(),
                emprestimo.getDataPrevistaDevolucao());
    }

    @PostMapping("/{id}/devolucao")
    public DevolucaoRegistrada registrarDevolucao(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @PathVariable("id") Long emprestimoId) {
        acesso.exigirEquipe(autorizacao);
        Emprestimo emprestimo = circulacao.registrarDevolucao(emprestimoId);

        return new DevolucaoRegistrada(
                emprestimo.getId(), emprestimo.getDataDevolucao(), emprestimo.getValorMulta());
    }

    public record DadosRetirada(Long usuarioId, String codigoExemplar) {
    }

    public record RetiradaRegistrada(Long id, Long usuarioId, String codigoExemplar,
            LocalDate dataRetirada, LocalDate dataPrevistaDevolucao) {
    }

    public record DevolucaoRegistrada(Long id, LocalDate dataDevolucao, BigDecimal valorMulta) {
    }
}
