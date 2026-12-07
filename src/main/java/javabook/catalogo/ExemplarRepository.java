package javabook.catalogo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    // Pelo nome deste método, o Spring Data gera a consulta do código.
    boolean existsByCodigo(String codigo);

    // Protege a cópia até a transação gravar a retirada ou ser desfeita.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Exemplar> findByCodigo(String codigo);
}
