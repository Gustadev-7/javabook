package javabook.relatorios;

import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javabook.usuarios.AcessoUsuario;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final AcessoUsuario acesso;
    private final Relatorios relatorios;

    public RelatorioController(AcessoUsuario acesso, Relatorios relatorios) {
        this.acesso = acesso;
        this.relatorios = relatorios;
    }

    @GetMapping
    public RelatorioGerencial consultar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fim", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        acesso.exigirAdministrador(autorizacao);

        if (inicio == null && fim == null) {
            YearMonth mesAtual = YearMonth.now();
            return relatorios.gerar(mesAtual.atDay(1), mesAtual.atEndOfMonth());
        }
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe as duas datas e use início anterior ou igual ao fim.");
        }

        return relatorios.gerar(inicio, fim);
    }
}
