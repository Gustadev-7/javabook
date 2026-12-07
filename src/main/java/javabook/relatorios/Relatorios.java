package javabook.relatorios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javabook.catalogo.Exemplar;
import javabook.circulacao.Emprestimo;
import javabook.circulacao.EmprestimoRepository;
import javabook.relatorios.RelatorioGerencial.EmprestimoEmAtraso;
import javabook.relatorios.RelatorioGerencial.Inadimplencia;
import javabook.relatorios.RelatorioGerencial.LivroEmprestado;
import javabook.relatorios.RelatorioGerencial.MovimentoMensal;

@Service
public class Relatorios {

    private static final int RETIRADAS = 0;
    private static final int DEVOLUCOES = 1;

    private final EmprestimoRepository emprestimos;

    public Relatorios(EmprestimoRepository emprestimos) {
        this.emprestimos = emprestimos;
    }

    @Transactional(readOnly = true)
    public RelatorioGerencial gerar(LocalDate inicio, LocalDate fim) {
        Map<Long, LivroEmprestado> ranking = new HashMap<>();
        Set<Long> leitoresAtivos = new HashSet<>();
        Map<Integer, long[][]> movimentoPorAno = new TreeMap<>();
        BigDecimal multasRegistradas = BigDecimal.ZERO;

        for (Emprestimo emprestimo : emprestimos.buscarMovimentacao(inicio, fim)) {
            LocalDate retirada = emprestimo.getDataRetirada();
            LocalDate devolucao = emprestimo.getDataDevolucao();

            if (estaNoPeriodo(retirada, inicio, fim)) {
                somarRetirada(ranking, emprestimo.getExemplar());
                leitoresAtivos.add(emprestimo.getUsuario().getId());
                contarMovimento(movimentoPorAno, retirada, RETIRADAS);
            }

            if (estaNoPeriodo(devolucao, inicio, fim)) {
                contarMovimento(movimentoPorAno, devolucao, DEVOLUCOES);
                if (emprestimo.getValorMulta() != null) {
                    multasRegistradas = multasRegistradas.add(emprestimo.getValorMulta());
                }
            }
        }

        List<LivroEmprestado> livrosMaisEmprestados = ranking.values().stream()
                .sorted(Comparator.comparingLong(LivroEmprestado::retiradas).reversed()
                        .thenComparing(LivroEmprestado::titulo)
                        .thenComparing(LivroEmprestado::livroId))
                .toList();

        return new RelatorioGerencial(inicio, fim, livrosMaisEmprestados, leitoresAtivos.size(),
                consultarInadimplencia(multasRegistradas), resumirMovimento(movimentoPorAno));
    }

    private boolean estaNoPeriodo(LocalDate dia, LocalDate inicio, LocalDate fim) {
        return dia != null && !dia.isBefore(inicio) && !dia.isAfter(fim);
    }

    private void somarRetirada(Map<Long, LivroEmprestado> ranking, Exemplar exemplar) {
        Long livroId = exemplar.idDoLivro();
        ranking.compute(livroId, (id, total) ->
                new LivroEmprestado(id, exemplar.tituloDoLivro(), total == null ? 1 : total.retiradas() + 1));
    }

    private void contarMovimento(Map<Integer, long[][]> movimentoPorAno, LocalDate data, int operacao) {
        // Cada matriz tem uma linha por mês e uma coluna por tipo de movimento.
        long[][] meses = movimentoPorAno.computeIfAbsent(data.getYear(), ano -> new long[12][2]);
        meses[data.getMonthValue() - 1][operacao]++;
    }

    private List<MovimentoMensal> resumirMovimento(Map<Integer, long[][]> movimentoPorAno) {
        List<MovimentoMensal> movimentos = new ArrayList<>();
        for (var ano : movimentoPorAno.entrySet()) {
            for (int mes = 0; mes < ano.getValue().length; mes++) {
                long[] totais = ano.getValue()[mes];
                if (totais[RETIRADAS] + totais[DEVOLUCOES] > 0) {
                    String periodo = YearMonth.of(ano.getKey(), mes + 1).toString();
                    movimentos.add(new MovimentoMensal(periodo, totais[RETIRADAS], totais[DEVOLUCOES]));
                }
            }
        }
        return movimentos;
    }

    private Inadimplencia consultarInadimplencia(BigDecimal multasRegistradas) {
        LocalDate hoje = LocalDate.now();
        List<EmprestimoEmAtraso> atrasos = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos.buscarEmAtraso(hoje)) {
            LocalDate vencimento = emprestimo.getDataPrevistaDevolucao();
            atrasos.add(new EmprestimoEmAtraso(
                    emprestimo.getId(),
                    emprestimo.getUsuario().getId(),
                    emprestimo.getUsuario().getNome(),
                    emprestimo.getExemplar().tituloDoLivro(),
                    vencimento,
                    ChronoUnit.DAYS.between(vencimento, hoje)));
        }
        return new Inadimplencia(hoje, atrasos, multasRegistradas);
    }
}
