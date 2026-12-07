package javabook.circulacao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // Dois pedidos de devolução do mesmo empréstimo precisam ser processados em sequência.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Emprestimo> findParaDevolucaoById(Long id);
}
