package javabook.circulacao;

// As etapas de uma reserva, na ordem em que acontecem (RF08 e RF10).
public enum SituacaoReserva {
    // O leitor está na fila esperando uma cópia ser devolvida.
    AGUARDANDO,
    // Uma cópia foi devolvida e separada para ele. Falta só ir buscar.
    AGUARDANDO_RETIRADA,
    // O leitor retirou a cópia separada. A reserva terminou.
    ATENDIDA
}
