package javabook.catalogo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    // Pelo nome deste método, o Spring Data gera a consulta do código.
    boolean existsByCodigo(String codigo);

    Optional<Exemplar> findByCodigo(String codigo);

    @Query("select e.livro.id from Exemplar e where e.codigo = :codigo")
    Optional<Long> buscarLivroIdPorCodigo(@Param("codigo") String codigo);
}
