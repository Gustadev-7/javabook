package javabook.avisos;

import java.time.LocalDate;

public record Aviso(Tipo tipo, String tituloLivro, String codigoExemplar,
        LocalDate dataPrevistaDevolucao, String mensagem) {

    public enum Tipo {
        EMPRESTIMO_CONFIRMADO("Seu empréstimo foi confirmado."),
        VENCIMENTO_PROXIMO("O prazo de devolução está próximo."),
        EMPRESTIMO_EM_ATRASO("O prazo de devolução já passou."),
        RESERVA_DISPONIVEL("Sua reserva está pronta para retirada.");

        private final String mensagem;

        Tipo(String mensagem) {
            this.mensagem = mensagem;
        }

        String mensagem() {
            return mensagem;
        }
    }
}
