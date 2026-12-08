package javabook.catalogo;

// Um enum limita a situação da cópia aos valores que o sistema conhece.
public enum SituacaoExemplar {
    // Na estante, pronta para ser emprestada.
    DISPONIVEL,
    // Com um leitor.
    EMPRESTADO,
    // Separada na devolução para o primeiro leitor da fila de reservas (RF08).
    RESERVADO
}