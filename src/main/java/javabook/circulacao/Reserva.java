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

// Entidade: um lugar na fila de espera de um livro (RF08).
// A reserva aponta para o LIVRO, porque o leitor aceita qualquer cópia.
// A cópia específica só é escolhida quando alguma é devolvida.
@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quem está esperando. Muitas reservas podem ser do mesmo usuário.
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // De qual livro. Muitas reservas podem ser do mesmo livro: essa é a fila.
    @ManyToOne(optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Sem optional = false: fica vazio (null) enquanto o leitor espera.
    // Só é preenchido quando uma cópia é separada para ele.
    @ManyToOne
    @JoinColumn(name = "exemplar_id")
    private Exemplar exemplar;

    // Data e hora da reserva. Define a ordem da fila: quem chegou antes é atendido antes.
    @Column(name = "feita_em", nullable = false)
    private LocalDateTime feitaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoReserva situacao;

    // Construtor usado pelo JPA ao carregar uma reserva do banco.
    protected Reserva() {
    }

    // Construtor usado ao entrar na fila. Sem "public": só a Circulacao cria reservas.
    Reserva(Usuario leitor, Livro livro) {
        this.usuario = leitor;
        this.livro = livro;
        this.feitaEm = LocalDateTime.now();
        this.situacao = SituacaoReserva.AGUARDANDO;
    }

    // Chamado na devolução quando esta é a primeira reserva da fila.
    // AGUARDANDO → AGUARDANDO_RETIRADA. A cópia passa de DISPONIVEL para RESERVADO.
    void separarExemplar(Exemplar exemplar) {
        exemplar.reservar();
        this.exemplar = exemplar;
        this.situacao = SituacaoReserva.AGUARDANDO_RETIRADA;
    }

    // Chamado quando o leitor retira a cópia separada. AGUARDANDO_RETIRADA → ATENDIDA.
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
