package javabook.circulacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javabook.usuarios.AcessoUsuario;

// Controller dos empréstimos: retirada (RF07), devolução (RF10), renovação (RF09)
// e histórico (RF02). Ele só confere o acesso e monta as respostas;
// as regras de negócio ficam no serviço Circulacao.
@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final AcessoUsuario acesso;
    private final Circulacao circulacao;

    public EmprestimoController(AcessoUsuario acesso, Circulacao circulacao) {
        this.acesso = acesso;
        this.circulacao = circulacao;
    }

    // POST /emprestimos — a equipe registra que um leitor retirou uma cópia no balcão.
    // Só OPERADOR ou ADMIN. Corpo: { "usuarioId": 2, "codigoExemplar": "JB-0001" }.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RetiradaRegistrada registrarRetirada(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @RequestBody DadosRetirada dados) {
        acesso.exigirEquipe(autorizacao);
        Emprestimo emprestimo = circulacao.registrarRetirada(dados.usuarioId(), dados.codigoExemplar());

        // Monta a resposta só com o necessário, em vez de devolver a entidade inteira.
        return new RetiradaRegistrada(
                emprestimo.getId(),
                emprestimo.getUsuario().getId(),
                emprestimo.getExemplar().getCodigo(),
                emprestimo.getDataRetirada(),
                emprestimo.getDataPrevistaDevolucao());
    }

    // POST /emprestimos/{id}/devolucao — a equipe registra a devolução. Só OPERADOR ou ADMIN.
    // A resposta mostra a data e o valor da multa (zero se foi no prazo).
    @PostMapping("/{id}/devolucao")
    public DevolucaoRegistrada registrarDevolucao(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @PathVariable("id") Long emprestimoId) {
        acesso.exigirEquipe(autorizacao);
        Emprestimo emprestimo = circulacao.registrarDevolucao(emprestimoId);

        return new DevolucaoRegistrada(
                emprestimo.getId(), emprestimo.getDataDevolucao(), emprestimo.getValorMulta());
    }

    // POST /emprestimos/{id}/renovacao — o próprio leitor adia o vencimento em 7 dias.
    // Qualquer usuário logado pode chamar, mas a Circulacao só encontra o empréstimo
    // se ele for dessa pessoa.
    @PostMapping("/{id}/renovacao")
    public ResumoEmprestimo renovar(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao,
            @PathVariable("id") Long emprestimoId) {
        Long usuarioId = acesso.autenticar(autorizacao).getId();
        return resumir(circulacao.renovar(emprestimoId, usuarioId));
    }

    // GET /emprestimos/me — histórico do próprio leitor, do mais recente ao mais antigo.
    @GetMapping("/me")
    public List<ResumoEmprestimo> consultarHistorico(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacao) {
        Long usuarioId = acesso.autenticar(autorizacao).getId();
        // stream().map(...).toList(): transforma cada Emprestimo num ResumoEmprestimo.
        // this::resumir é uma referência ao método resumir desta classe.
        return circulacao.listarHistorico(usuarioId).stream()
                .map(this::resumir)
                .toList();
    }

    // Converte um empréstimo no formato de resposta usado pela renovação e pelo histórico.
    private ResumoEmprestimo resumir(Emprestimo emprestimo) {
        return new ResumoEmprestimo(
                emprestimo.getId(),
                emprestimo.getExemplar().tituloDoLivro(),
                emprestimo.getExemplar().getCodigo(),
                emprestimo.getDataRetirada(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getValorMulta());
    }

    // Corpo do POST /emprestimos.
    public record DadosRetirada(Long usuarioId, String codigoExemplar) {
    }

    // Resposta da retirada.
    public record RetiradaRegistrada(Long id, Long usuarioId, String codigoExemplar,
            LocalDate dataRetirada, LocalDate dataPrevistaDevolucao) {
    }

    // Resposta da devolução.
    public record DevolucaoRegistrada(Long id, LocalDate dataDevolucao, BigDecimal valorMulta) {
    }

    // Resposta da renovação e de cada item do histórico.
    public record ResumoEmprestimo(Long id, String tituloLivro, String codigoExemplar,
            LocalDate dataRetirada, LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
            BigDecimal valorMulta) {
    }
}
