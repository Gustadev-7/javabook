package javabook.catalogo;

// Exceção do domínio: alguém tentou emprestar ou separar uma cópia que não está livre.
// Herança: estende IllegalStateException ("estado inválido para esta operação"),
// que por sua vez estende RuntimeException. Por isso é unchecked: o Java não obriga
// quem chama emprestar() a usar try/catch.
public class ExemplarIndisponivelException extends IllegalStateException {

    // super(...) chama o construtor da classe mãe e define a mensagem do erro.
    public ExemplarIndisponivelException() {
        super("Exemplar indisponível para empréstimo.");
    }
}
