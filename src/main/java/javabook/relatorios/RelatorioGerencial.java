package javabook.relatorios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RelatorioGerencial(LocalDate inicio, LocalDate fim,
        List<LivroEmprestado> livrosMaisEmprestados, int usuariosAtivos,
        Inadimplencia inadimplencia, List<MovimentoMensal> movimentacao) {

    public record LivroEmprestado(Long livroId, String titulo, long retiradas) {
    }

    public record Inadimplencia(LocalDate dataDeReferencia, List<EmprestimoEmAtraso> emprestimosEmAtraso,
            BigDecimal totalMultasRegistradas) {
    }

    public record EmprestimoEmAtraso(Long emprestimoId, Long leitorId, String nomeLeitor,
            String tituloLivro, LocalDate vencimento, long diasDeAtraso) {
    }

    public record MovimentoMensal(String mes, long retiradas, long devolucoes) {
    }
}
