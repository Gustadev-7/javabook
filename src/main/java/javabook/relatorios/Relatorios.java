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

// Serviço que calcula os quatro relatórios do RF13.
// É a classe que mais usa coleções (Unidade 08) e matrizes (Unidade 04).
@Service
public class Relatorios {

    // Índices das colunas da matriz de movimentação: 0 = retiradas, 1 = devoluções.
    // Nomes no lugar de números soltos deixam meses[mes][RETIRADAS] fácil de ler.
    private static final int RETIRADAS = 0;
    private static final int DEVOLUCOES = 1;

    private final EmprestimoRepository emprestimos;

    public Relatorios(EmprestimoRepository emprestimos) {
        this.emprestimos = emprestimos;
    }

    // Percorre os empréstimos do período uma única vez e alimenta os quatro relatórios.
    @Transactional(readOnly = true)
    public RelatorioGerencial gerar(LocalDate inicio, LocalDate fim) {
        // HashMap: para cada ID de livro, quantas vezes ele foi retirado.
        Map<Long, LivroEmprestado> ranking = new HashMap<>();
        // HashSet: um conjunto não aceita repetição. Se o mesmo leitor retirar 3 livros,
        // o ID dele entra uma vez só. O tamanho do conjunto = leitores diferentes.
        Set<Long> leitoresAtivos = new HashSet<>();
        // TreeMap: um mapa que mantém as chaves (os anos) em ordem crescente.
        // Para cada ano, uma matriz de 12 linhas (meses) por 2 colunas (retiradas e devoluções).
        Map<Integer, long[][]> movimentoPorAno = new TreeMap<>();
        BigDecimal multasRegistradas = BigDecimal.ZERO;

        for (Emprestimo emprestimo : emprestimos.buscarMovimentacao(inicio, fim)) {
            LocalDate retirada = emprestimo.getDataRetirada();
            LocalDate devolucao = emprestimo.getDataDevolucao();

            // A retirada aconteceu no período: conta no ranking, nos ativos e na movimentação.
            if (estaNoPeriodo(retirada, inicio, fim)) {
                somarRetirada(ranking, emprestimo.getExemplar());
                leitoresAtivos.add(emprestimo.getUsuario().getId());
                contarMovimento(movimentoPorAno, retirada, RETIRADAS);
            }

            // A devolução aconteceu no período: conta na movimentação e soma a multa.
            if (estaNoPeriodo(devolucao, inicio, fim)) {
                contarMovimento(movimentoPorAno, devolucao, DEVOLUCOES);
                if (emprestimo.getValorMulta() != null) {
                    // BigDecimal não muda: add() devolve um valor NOVO, por isso a atribuição.
                    multasRegistradas = multasRegistradas.add(emprestimo.getValorMulta());
                }
            }
        }

        // Ordena o ranking: mais retiradas primeiro; empate decidido pelo título e depois pelo ID.
        // reversed() inverte a ordem crescente para decrescente.
        List<LivroEmprestado> livrosMaisEmprestados = ranking.values().stream()
                .sorted(Comparator.comparingLong(LivroEmprestado::retiradas).reversed()
                        .thenComparing(LivroEmprestado::titulo)
                        .thenComparing(LivroEmprestado::livroId))
                .toList();

        return new RelatorioGerencial(inicio, fim, livrosMaisEmprestados, leitoresAtivos.size(),
                consultarInadimplencia(multasRegistradas), resumirMovimento(movimentoPorAno));
    }

    // true se a data existe e está entre início e fim, incluindo os dois dias.
    private boolean estaNoPeriodo(LocalDate dia, LocalDate inicio, LocalDate fim) {
        return dia != null && !dia.isBefore(inicio) && !dia.isAfter(fim);
    }

    // Soma 1 retirada para o livro da cópia.
    // compute: se o livro ainda não está no mapa (total == null), começa em 1;
    // senão, cria um registro novo com o total anterior + 1.
    private void somarRetirada(Map<Long, LivroEmprestado> ranking, Exemplar exemplar) {
        Long livroId = exemplar.idDoLivro();
        ranking.compute(livroId, (id, total) ->
                new LivroEmprestado(id, exemplar.tituloDoLivro(), total == null ? 1 : total.retiradas() + 1));
    }

    private void contarMovimento(Map<Integer, long[][]> movimentoPorAno, LocalDate data, int operacao) {
        // Cada matriz tem uma linha por mês e uma coluna por tipo de movimento.
        // Na primeira vez que aparece um ano, cria a matriz dele zerada.
        long[][] meses = movimentoPorAno.computeIfAbsent(data.getYear(), ano -> new long[12][2]);
        // Os meses vão de 1 a 12, mas as linhas da matriz vão de 0 a 11: por isso o - 1.
        meses[data.getMonthValue() - 1][operacao]++;
    }

    // Transforma as matrizes em uma lista de meses, pulando os meses sem movimento.
    private List<MovimentoMensal> resumirMovimento(Map<Integer, long[][]> movimentoPorAno) {
        List<MovimentoMensal> movimentos = new ArrayList<>();
        // var deixa o Java descobrir o tipo sozinho (aqui, uma entrada do mapa: ano → matriz).
        for (var ano : movimentoPorAno.entrySet()) {
            for (int mes = 0; mes < ano.getValue().length; mes++) {
                // Uma linha da matriz: um vetor com [retiradas, devoluções] daquele mês.
                long[] totais = ano.getValue()[mes];
                if (totais[RETIRADAS] + totais[DEVOLUCOES] > 0) {
                    // YearMonth.toString() gera o texto "2026-12".
                    String periodo = YearMonth.of(ano.getKey(), mes + 1).toString();
                    movimentos.add(new MovimentoMensal(periodo, totais[RETIRADAS], totais[DEVOLUCOES]));
                }
            }
        }
        return movimentos;
    }

    // Lista os empréstimos atrasados HOJE (independe do período escolhido),
    // com os dias de atraso de cada um, e junta o total de multas do período.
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
