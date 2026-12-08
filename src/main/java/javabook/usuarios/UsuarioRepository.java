package javabook.usuarios;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// Repositório: a parte do sistema que busca e grava usuários no banco.
// É só uma interface. O Spring Data cria a implementação quando a aplicação sobe.
// JpaRepository<Usuario, Long> já traz save, findById, findAll e outros métodos prontos:
// Usuario é a entidade e Long é o tipo do seu ID.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Pelo nome do método, o Spring monta a consulta "existe algum usuário com este e-mail?".
    // Usado no cadastro e na atualização do perfil para impedir e-mails repetidos.
    boolean existsByEmail(String email);

    // Optional representa uma busca que pode não encontrar a conta.
    // Usado no login para achar o usuário pelo e-mail digitado.
    Optional<Usuario> findByEmail(String email);

    // Busca o usuário que tem este hash de token E cujo vencimento é depois de "agora".
    // Se o token estiver errado ou vencido, a busca volta vazia e o acesso é negado.
    Optional<Usuario> findByTokenHashAndTokenExpiraEmAfter(String tokenHash, Instant agora);
}
