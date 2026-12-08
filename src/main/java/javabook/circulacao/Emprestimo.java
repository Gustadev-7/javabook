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

// Entidade: um empréstimo de uma cópia para um leitor (RF07, RF10 e RF11).
// Aponta para o EXEMPLAR, e não para o livro, porque a biblioteca entrega uma cópia
// específica e precisa saber qual voltou.
@Entity
@Table(name = "emprestimo")
public class Emprestimo {

    // BigDecimal guarda dinheiro sem erro de arredondamento (double erraria centavos).
    // O valor é criado a partir do texto "1.00" para ser exato.
    private static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Associação com o leitor. Coluna usuario_id na tabela emprestimo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Associação com a cópia emprestada. Coluna exemplar_id.
    // Uma cópia tem vários empréstimos ao longo do tempo (o histórico dela).
    @ManyToOne(optional = false)
    @JoinColumn(name = "exemplar_id", nullable = false)
    private Exemplar exemplar;

    // LocalDate guarda só a data (dia, mês e ano), sem horário.
    @Column(name = "data_retirada", nullable = false)
    private LocalDate dataRetirada;

    // O vencimento. Começa 7 dias depois da retirada e avança a cada renovação.
    @Column(name = "data_prevista_devolucao", nullable = false)
    private LocalDate dataPrevistaDevolucao;

    // Vazio (null) enquanto o empréstimo está em andamento.
    // Preenchido na devolução: é assim que o sistema sabe se o livro já voltou.
    @Column(name = "data_devolucao")
    private LocalDate dataDevolucao;

    // precision = 19 e scale = 2: até 19 dígitos, sendo 2 depois da vírgula (centavos).
    @Column(name = "valor_multa", precision = 19, scale = 2)
    private BigDecimal valorMulta;

    // Construtor usado pelo JPA ao carregar um empréstimo do banco.
    protected Emprestimo() {
    }

    // Construtor usado na retirada. Sem "public": só a Circulacao cria empréstimos.
    Emprestimo(Usuario usuario, Exemplar exemplar, LocalDate dataRetirada,
            LocalDate dataPrevistaDevolucao) {
        this.usuario = usuario;
        this.exemplar = exemplar;
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    // Fecha o empréstimo e calcula a multa (RF11): R$ 1,00 por dia de atraso.
    void registrarDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
        // A diferença é negativa antes do vencimento, então usamos zero nesses casos.
        // Exemplo: vencia dia 10, devolveu dia 13 → 3 dias de atraso → R$ 3,00.
        long diasDeAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataDevolucao));
        valorMulta = MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso));
    }

    // Renovação (RF09): soma os dias ao vencimento atual, não à data de hoje.
    // "dias" é um int, passado por valor: o método recebe uma cópia do número.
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
