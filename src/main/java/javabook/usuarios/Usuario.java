package javabook.usuarios;

import java.time.Instant;

import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
@DynamicUpdate // O Hibernate atualiza só as colunas que mudaram na transação.
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PapelUsuario papel;

    // Estes dois campos ficam vazios até o primeiro login.
    @Column(name = "token_hash", unique = true, length = 64)
    private String tokenHash;

    @Column(name = "token_expira_em")
    private Instant tokenExpiraEm;

    // O JPA usa este construtor ao carregar um usuário do banco.
    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;

        // O cadastro público sempre cria um leitor.
        this.papel = PapelUsuario.LEITOR;
    }

    String senhaHash() {
        return senhaHash;
    }

    void registrarToken(String tokenHash, Instant expiraEm) {
        // Um novo login substitui os dados do token anterior.
        this.tokenHash = tokenHash;
        this.tokenExpiraEm = expiraEm;
    }

    void atualizarPerfil(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public PapelUsuario getPapel() {
        return papel;
    }
}
