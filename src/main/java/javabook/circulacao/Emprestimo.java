package javabook.circulacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import javabook.catalogo.Exemplar;
import javabook.usuarios.Usuario;

@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    private static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "exemplar_id", nullable = false)
    private Exemplar exemplar;

    @Column(name = "data_retirada", nullable = false)
    private LocalDate dataRetirada;

    @Column(name = "data_prevista_devolucao", nullable = false)
    private LocalDate dataPrevistaDevolucao;

    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;

    @Column(name = "valor_multa", precision = 19, scale = 2)
    private BigDecimal valorMulta;

    protected Emprestimo() {
    }

    Emprestimo(Usuario usuario, Exemplar exemplar, LocalDate dataRetirada,
            LocalDate dataPrevistaDevolucao) {
        this.usuario = usuario;
        this.exemplar = exemplar;
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    void registrarDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
        // A diferença é negativa antes do vencimento, então usamos zero nesses casos.
        long diasDeAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataDevolucao));
        valorMulta = MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso));
    }

    void renovar(int dias) {
        dataPrevistaDevolucao = dataPrevistaDevolucao.plusDays(dias);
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

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public BigDecimal getValorMulta() {
        return valorMulta;
    }
}
