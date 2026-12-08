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

// Controller dos relatórios gerenciais (RF13).
@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final AcessoUsuario acesso;
    private final Relatorios relatorios;

    public RelatorioController(AcessoUsuario acesso, Relatorios relatorios) {
        this.acesso = acesso;
        this.relatorios = relatorios;
    }

    // GET /relatorios?inicio=2026-12-01&fim=2026-12-31 — só ADMIN.
    // As duas datas são opcionais (required = false). @DateTimeFormat ISO.DATE
    // converte o texto "2026-12-01" num LocalDate.
    @GetMapping
    public RelatorioGerencial consultar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestParam(name = "inicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "fim", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        acesso.exigirAdministrador(autorizacao);

        // Sem datas: usa o mês atual inteiro, do dia 1 ao último dia.
        if (inicio == null && fim == null) {
            YearMonth mesAtual = YearMonth.now();
            return relatorios.gerar(mesAtual.atDay(1), mesAtual.atEndOfMonth());
        }
        // Só uma das datas, ou início depois do fim: erro 400.
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Informe as duas datas e use início anterior ou igual ao fim.");
        }

        return relatorios.gerar(inicio, fim);
    }
}
