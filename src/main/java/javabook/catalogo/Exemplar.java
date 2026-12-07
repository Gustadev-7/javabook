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
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoExemplar situacao;

    // Várias cópias podem apontar para o mesmo livro.
    // No H2, a coluna livro_id guarda o ID desse livro.
    @ManyToOne(optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Construtor usado pelo JPA ao carregar uma cópia gravada.
    protected Exemplar() {
    }

    public Exemplar(String codigo) {
        this.codigo = codigo;
        this.situacao = SituacaoExemplar.DISPONIVEL;
    }

    // Livro chama este método para ligar a cópia antes de gravá-la.
    // A verificação também impede adicionar o mesmo objeto duas vezes.
    void vincularAoLivro(Livro livro) {
        if (this.livro != null) {
            throw new IllegalStateException("O exemplar já pertence a um livro.");
        }

        this.livro = livro;
    }

    public boolean estaDisponivel() {
        return situacao == SituacaoExemplar.DISPONIVEL;
    }

    public void emprestar() {
        if (!estaDisponivel()) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.EMPRESTADO;
    }

    public void reservar() {
        if (!estaDisponivel()) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.RESERVADO;
    }

    public void emprestarReservado() {
        if (situacao != SituacaoExemplar.RESERVADO) {
            throw new ExemplarIndisponivelException();
        }
        situacao = SituacaoExemplar.EMPRESTADO;
    }

    public void devolver() {
        if (situacao != SituacaoExemplar.EMPRESTADO) {
            throw new ExemplarNaoEmprestadoException();
        }
        situacao = SituacaoExemplar.DISPONIVEL;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public SituacaoExemplar getSituacao() {
        return situacao;
    }

    public String tituloDoLivro() {
        return livro.getTitulo();
    }

    public Long idDoLivro() {
        return livro.getId();
    }
}
