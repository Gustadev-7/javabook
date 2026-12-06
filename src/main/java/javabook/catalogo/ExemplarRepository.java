package javabook.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    // Pelo nome deste método, o Spring Data gera a consulta do código.
    boolean existsByCodigo(String codigo);
}