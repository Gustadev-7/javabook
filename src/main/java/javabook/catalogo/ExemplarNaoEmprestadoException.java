package javabook.catalogo;

public class ExemplarNaoEmprestadoException extends IllegalStateException {

    public ExemplarNaoEmprestadoException() {
        super("O exemplar precisa estar emprestado para ser devolvido.");
    }
}
