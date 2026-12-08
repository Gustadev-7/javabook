package javabook.avisos;

import java.time.LocalDate;

// Um aviso mostrado no painel do leitor (RF12).
// É um record: só carrega dados, não vira tabela no banco. Os avisos são montados
// em memória a partir dos empréstimos e das reservas.
public record Aviso(Tipo tipo, String tituloLivro, String codigoExemplar,
        LocalDate dataPrevistaDevolucao, String mensagem) {

    // Os quatro tipos de aviso pedidos no RF12.
    // Este enum tem um atributo e um construtor: cada valor já nasce com sua mensagem.
    public enum Tipo {
        EMPRESTIMO_CONFIRMADO("Seu empréstimo foi confirmado."),
        VENCIMENTO_PROXIMO("O prazo de devolução está próximo."),
        EMPRESTIMO_EM_ATRASO("O prazo de devolução já passou."),
        RESERVA_DISPONIVEL("Sua reserva está pronta para retirada.");

        private final String mensagem;

        // Construtor do enum: o Java o chama uma vez para cada valor da lista acima.
        Tipo(String mensagem) {
            this.mensagem = mensagem;
        }

        String mensagem() {
            return mensagem;
        }
    }
}
