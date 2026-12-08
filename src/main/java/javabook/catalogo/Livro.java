package javabook.catalogo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.OneToMany;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

// Cada objeto Livro representa uma linha na tabela livro.
// O livro é a OBRA: os dados aqui são iguais para todas as cópias (RF04).
// Cada cópia física é um objeto Exemplar.
@Entity
@Table(name = "livro")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o ID ao inserir.
    private Long id;

    // Atributos sem @Column viram colunas com o mesmo nome do atributo.
    private String titulo;
    private String autor;
    private String editora;

    // Integer (e não int) permite deixar o ano em branco: um Integer pode ser null.
    @Column(name = "ano_publicacao") // Nome da coluna no banco.
    private Integer anoPublicacao;

    @Column(unique = true) // O banco impede repetir um ISBN cadastrado.
    private String isbn;

    @Lob // Permite guardar uma sinopse de texto longa.
    private String sinopse;

    // Guarda só o endereço da imagem da capa, não a imagem em si.
    @Column(name = "capa_url")
    private String capaUrl;

    private String categoria;

    // mappedBy aponta para o atributo "livro" da classe Exemplar.
    // O Hibernate usa esse vínculo para carregar as cópias deste livro.
    // Associação 1 para N: um livro tem zero ou mais exemplares.
    // A lista não vira coluna; a ligação fica na coluna livro_id da tabela exemplar.
    // Não tem getter, então não aparece no JSON do livro (isso evita um laço infinito
    // livro → exemplares → livro → ...).
    @OneToMany(mappedBy = "livro")
    private List<Exemplar> exemplares = new ArrayList<>();

    // O JPA usa este construtor ao montar um Livro a partir do banco.
    protected Livro() {
    }

    // Usamos este construtor para cadastrar um livro. O banco gera o ID.
    public Livro(String titulo, String autor, String editora,
                 Integer anoPublicacao, String isbn, String sinopse,
                 String capaUrl, String categoria) {
        // "this.titulo" é o atributo do objeto; "titulo" sozinho é o parâmetro.
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.anoPublicacao = anoPublicacao;
        this.isbn = isbn;
        this.sinopse = sinopse;
        this.capaUrl = capaUrl;
        this.categoria = categoria;
    }

    // O Spring lê estes valores ao montar a resposta JSON.
    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getEditora() {
        return editora;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getSinopse() {
        return sinopse;
    }

    public String getCapaUrl() {
        return capaUrl;
    }

    public String getCategoria() {
        return categoria;
    }

    // Passagem de parâmetro por referência: o método recebe o próprio objeto Exemplar
    // e o altera. Quem chamou vê a mudança, porque é o mesmo objeto na memória.
    public void adicionarExemplar(Exemplar exemplar) {
        // Primeiro, a cópia passa a apontar para este livro.
        // Depois, este livro passa a incluir a cópia na sua lista.
        exemplar.vincularAoLivro(this);
        exemplares.add(exemplar);
    }

    // A quantidade de exemplares do RF04 é calculada, não guardada numa coluna.
    // Assim, o número nunca fica diferente das cópias realmente cadastradas.
    public int contarExemplares() {
        return exemplares.size();
    }

    public int contarExemplaresDisponiveis() {
        int quantidade = 0;

        // Percorre a lista e soma um para cada cópia disponível.
        for (Exemplar exemplar : exemplares) {
            if (exemplar.estaDisponivel()) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public List<Exemplar> listarExemplares() {
        // Devolve uma cópia da lista que quem chamou pode consultar.
        // A cópia não pode ser alterada: ninguém de fora adiciona exemplares sem passar
        // por adicionarExemplar() (encapsulamento).
        return List.copyOf(exemplares);
    }
}