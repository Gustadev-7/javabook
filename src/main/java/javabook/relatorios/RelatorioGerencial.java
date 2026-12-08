package javabook.relatorios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Formato da resposta de GET /relatorios (RF13). Records só carregam dados.
// Os records de dentro representam cada parte do relatório.
public record RelatorioGerencial(LocalDate inicio, LocalDate fim,
        List<LivroEmprestado> livrosMaisEmprestados, int usuariosAtivos,
        Inadimplencia inadimplencia, List<MovimentoMensal> movimentacao) {

    // Uma linha do ranking de livros mais alugados.
    public record LivroEmprestado(Long livroId, String titulo, long retiradas) {
    }

    // Inadimplência: empréstimos atrasados hoje e total de multas do período.
    public record Inadimplencia(LocalDate dataDeReferencia, List<EmprestimoEmAtraso> emprestimosEmAtraso,
            BigDecimal totalMultasRegistradas) {
    }

    // Um empréstimo atrasado, com quem está devendo e há quantos dias.
    public record EmprestimoEmAtraso(Long emprestimoId, Long leitorId, String nomeLeitor,
            String tituloLivro, LocalDate vencimento, long diasDeAtraso) {
    }

    // Movimentação do acervo num mês, como "2026-12".
    public record MovimentoMensal(String mes, long retiradas, long devolucoes) {
    }
}
