package javabook.catalogo;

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

    // O JPA usa este construtor ao montar um Livro a partir do banco.
    protected Livro() {
    }
}