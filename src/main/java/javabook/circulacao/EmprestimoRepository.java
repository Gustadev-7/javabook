package javabook.circulacao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    @Query("select e.exemplar.livro.id from Emprestimo e where e.id = :id")
    Optional<Long> buscarLivroId(@Param("id") Long id);
}
