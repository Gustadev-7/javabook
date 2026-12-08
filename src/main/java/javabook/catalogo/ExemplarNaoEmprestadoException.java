package javabook.catalogo;

// Exceção do domínio: alguém tentou devolver uma cópia que não estava emprestada.
// Uma classe por regra quebrada: o nome da exceção já diz o que deu errado.
// Também herda de IllegalStateException e, portanto, é unchecked.
public class ExemplarNaoEmprestadoException extends IllegalStateException {

    // super(...) chama o construtor da classe mãe e define a mensagem do erro.
    public ExemplarNaoEmprestadoException() {
        super("O exemplar precisa estar emprestado para ser devolvido.");
    }
}
