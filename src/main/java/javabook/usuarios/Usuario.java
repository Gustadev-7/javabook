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

// Entidade: cada objeto Usuario corresponde a uma linha da tabela "usuario" no banco.
// Guarda os dados da conta, a senha (só o hash), o papel e o token do último login.
@Entity
@Table(name = "usuario")
@DynamicUpdate // O Hibernate atualiza só as colunas que mudaram na transação.
public class Usuario {

    // Chave primária. O banco gera o número sozinho ao inserir (IDENTITY).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false: o banco não aceita usuário sem nome.
    @Column(nullable = false)
    private String nome;

    // unique = true: o banco também impede dois usuários com o mesmo e-mail.
    @Column(nullable = false, unique = true)
    private String email;

    // Só o hash BCrypt da senha é guardado. A senha original nunca chega ao banco.
    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    // EnumType.STRING grava o nome do papel ("LEITOR"), e não um número (0, 1, 2).
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PapelUsuario papel;

    // Estes dois campos ficam vazios até o primeiro login.
    // tokenHash guarda o hash SHA-256 do token, que tem sempre 64 caracteres.
    @Column(name = "token_hash", unique = true, length = 64)
    private String tokenHash;

    // Momento em que o token deixa de valer (24 horas depois do login).
    @Column(name = "token_expira_em")
    private Instant tokenExpiraEm;

    // O JPA usa este construtor ao carregar um usuário do banco.
    // É protected para que o resto do código não crie um usuário vazio.
    protected Usuario() {
    }

    // Construtor usado no cadastro. Recebe a senha já transformada em hash.
    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;

        // O cadastro público sempre cria um leitor.
        this.papel = PapelUsuario.LEITOR;
    }

    // Sem "public": só as classes do pacote usuarios enxergam o hash da senha.
    // Por isso ele nunca aparece nas respostas JSON (encapsulamento).
    String senhaHash() {
        return senhaHash;
    }

    // Chamado pelo login. Visível só dentro do pacote.
    void registrarToken(String tokenHash, Instant expiraEm) {
        // Um novo login substitui os dados do token anterior.
        this.tokenHash = tokenHash;
        this.tokenExpiraEm = expiraEm;
    }

    // Chamado pelo PUT /usuarios/me depois das validações.
    // Não existe setNome ou setEmail: esta é a única forma de alterar esses dados.
    // Não há save(): o Hibernate percebe a mudança no fim da transação (dirty checking).
    void atualizarPerfil(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    // Getters públicos: o Spring os usa para montar as respostas JSON.
    // Não há getter para a senha nem para o token.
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
