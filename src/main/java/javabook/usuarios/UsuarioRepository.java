package javabook.usuarios;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    // Optional representa uma busca que pode não encontrar a conta.
    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByTokenHashAndTokenExpiraEmAfter(String tokenHash, Instant agora);
}
