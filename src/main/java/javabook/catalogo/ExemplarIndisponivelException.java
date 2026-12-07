package javabook.catalogo;

public class ExemplarIndisponivelException extends IllegalStateException {

    public ExemplarIndisponivelException() {
        super("Exemplar indisponível para empréstimo.");
    }
}
