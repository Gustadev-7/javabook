package javabook.circulacao;

import java.time.LocalDateTime;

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

import javabook.catalogo.Exemplar;
import javabook.catalogo.Livro;
import javabook.usuarios.Usuario;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne
    @JoinColumn(name = "exemplar_id")
    private Exemplar exemplar;

    @Column(name = "feita_em", nullable = false)
    private LocalDateTime feitaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoReserva situacao;

    protected Reserva() {
    }

    Reserva(Usuario leitor, Livro livro) {
        this.usuario = leitor;
        this.livro = livro;
        this.feitaEm = LocalDateTime.now();
        this.situacao = SituacaoReserva.AGUARDANDO;
    }

    void separarExemplar(Exemplar exemplar) {
        exemplar.reservar();
        this.exemplar = exemplar;
        this.situacao = SituacaoReserva.AGUARDANDO_RETIRADA;
    }

    void atender() {
        situacao = SituacaoReserva.ATENDIDA;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public SituacaoReserva getSituacao() {
        return situacao;
    }
}
