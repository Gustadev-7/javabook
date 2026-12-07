package javabook.circulacao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    @Query("select e.exemplar.livro.id from Emprestimo e where e.id = :id")
    Optional<Long> buscarLivroId(@Param("id") Long id);

    @Query("select e.exemplar.livro.id from Emprestimo e where e.id = :id and e.usuario.id = :usuarioId")
    Optional<Long> buscarLivroIdDoUsuario(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    @EntityGraph(attributePaths = {"exemplar", "exemplar.livro"})
    List<Emprestimo> findByUsuarioIdOrderByDataRetiradaAscIdAsc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    List<Emprestimo> findByDataDevolucaoIsNullOrderByIdAsc();

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    @Query("""
            select e from Emprestimo e
            where e.dataRetirada between :inicio and :fim
               or e.dataDevolucao between :inicio and :fim
            """)
    List<Emprestimo> buscarMovimentacao(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    @Query("""
            select e from Emprestimo e
            where e.dataDevolucao is null and e.dataPrevistaDevolucao < :hoje
            order by e.dataPrevistaDevolucao, e.id
            """)
    List<Emprestimo> buscarEmAtraso(@Param("hoje") LocalDate hoje);
}
