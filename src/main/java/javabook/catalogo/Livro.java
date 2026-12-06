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
@Entity
@Table(name = "livro")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o ID ao inserir.
    private Long id;

    private String titulo;
    private String autor;
    private String editora;

    @Column(name = "ano_publicacao") // Nome da coluna no banco.
    private Integer anoPublicacao;

    @Column(unique = true) // O banco impede repetir um ISBN cadastrado.
    private String isbn;

    @Lob // Permite guardar uma sinopse de texto longa.
    private String sinopse;

    @Column(name = "capa_url")
    private String capaUrl;

    private String categoria;

    // mappedBy aponta para o atributo "livro" da classe Exemplar.
    // O Hibernate usa esse vínculo para carregar as cópias deste livro.
    @OneToMany(mappedBy = "livro")
    private List<Exemplar> exemplares = new ArrayList<>();

    // O JPA usa este construtor ao montar um Livro a partir do banco.
    protected Livro() {
    }

    // Usamos este construtor para cadastrar um livro. O banco gera o ID.
    public Livro(String titulo, String autor, String editora,
                 Integer anoPublicacao, String isbn, String sinopse,
                 String capaUrl, String categoria) {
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

    public void adicionarExemplar(Exemplar exemplar) {
        // Primeiro, a cópia passa a apontar para este livro.
        // Depois, este livro passa a incluir a cópia na sua lista.
        exemplar.vincularAoLivro(this);
        exemplares.add(exemplar);
    }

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
        return List.copyOf(exemplares);
    }
}