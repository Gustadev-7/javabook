package javabook.catalogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Entidade: cada objeto Exemplar é uma CÓPIA FÍSICA de um livro (RF05).
// Cada cópia tem o próprio código e a própria situação.
@Entity
@Table(name = "exemplar")
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O banco exige um código e impede que duas cópias usem o mesmo valor.
    @Column(nullable = false, unique = true)
    private String codigo;

    // Grava o nome do estado, como DISPONIVEL, na coluna do banco.
    // Não tem setter: a situação só muda pelos métodos abaixo, que conferem a regra antes.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoExemplar situacao;

    // Várias cópias podem apontar para o mesmo livro.
    // No H2, a coluna livro_id guarda o ID desse livro.
    // optional = false e nullable = false: uma cópia não existe sem livro.
    @ManyToOne(optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Construtor usado pelo JPA ao carregar uma cópia gravada.
    protected Exemplar() {
    }

    // Toda cópia nova começa disponível.
    public Exemplar(String codigo) {
        this.codigo = codigo;
        this.situacao = SituacaoExemplar.DISPONIVEL;
    }

    // Livro chama este método para ligar a cópia antes de gravá-la.
    // A verificação também impede adicionar o mesmo objeto duas vezes.
    // Sem "public": só classes do pacote catalogo podem ligar uma cópia a um livro.
    void vincularAoLivro(Livro livro) {
        if (this.livro != null) {
            throw new IllegalStateException("O exemplar já pertence a um livro.");
        }

        this.livro = livro;
    }

    public boolean estaDisponivel() {
        return situacao == SituacaoExemplar.DISPONIVEL;
    }

    // DISPONIVEL → EMPRESTADO. Usado na retirada comum.
    public void emprestar() {
        if (!estaDisponivel()) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.EMPRESTADO;
    }

    // DISPONIVEL → RESERVADO. Usado na devolução, quando há alguém na fila:
    // a cópia é separada para o primeiro leitor da fila.
    public void reservar() {
        if (!estaDisponivel()) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.RESERVADO;
    }

    // RESERVADO → EMPRESTADO. Usado quando o leitor da vez retira a cópia separada.
    public void emprestarReservado() {
        if (situacao != SituacaoExemplar.RESERVADO) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.EMPRESTADO;
    }

    // EMPRESTADO → DISPONIVEL. Usado na devolução.
    public void devolver() {
        if (situacao != SituacaoExemplar.EMPRESTADO) {
            throw new ExemplarNaoEmprestadoException();
        }
        situacao = SituacaoExemplar.DISPONIVEL;
    }

    // Getters lidos pelo Spring na resposta JSON. Não existe getLivro(), então o JSON
    // do exemplar não inclui o livro inteiro (evita o laço livro → exemplar → livro).
    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public SituacaoExemplar getSituacao() {
        return situacao;
    }

    // Em vez de expor o objeto Livro, a cópia oferece só o que as outras partes precisam.
    // Usado no histórico, nos avisos e nos relatórios.
    public String tituloDoLivro() {
        return livro.getTitulo();
    }

    public Long idDoLivro() {
        return livro.getId();
    }
}
