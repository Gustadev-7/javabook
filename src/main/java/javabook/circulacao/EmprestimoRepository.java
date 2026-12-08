package javabook.circulacao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Repositório de empréstimos. Também serve aos avisos (RF12) e aos relatórios (RF13).
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // JPQL: navega empréstimo → cópia → livro e devolve só o ID do livro.
    // A devolução usa esse ID para travar o livro antes de mexer em qualquer coisa.
    @Query("select e.exemplar.livro.id from Emprestimo e where e.id = :id")
    Optional<Long> buscarLivroId(@Param("id") Long id);

    // Igual à de cima, mas só encontra o empréstimo se ele for deste usuário.
    // Na renovação, o empréstimo de outra pessoa simplesmente "não existe" (404).
    @Query("select e.exemplar.livro.id from Emprestimo e where e.id = :id and e.usuario.id = :usuarioId")
    Optional<Long> buscarLivroIdDoUsuario(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    // Histórico do leitor, do mais antigo ao mais recente (a pilha inverte depois).
    // @EntityGraph traz a cópia e o livro na mesma consulta, para mostrar o título.
    @EntityGraph(attributePaths = {"exemplar", "exemplar.livro"})
    List<Emprestimo> findByUsuarioIdOrderByDataRetiradaAscIdAsc(Long usuarioId);

    // Empréstimos ainda não devolvidos (dataDevolucao vazia). Usado pelos avisos.
    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    List<Emprestimo> findByDataDevolucaoIsNullOrderByIdAsc();

    // Empréstimos que tiveram retirada OU devolução dentro do período do relatório.
    // As três aspas (""") abrem um bloco de texto com várias linhas.
    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    @Query("""
            select e from Emprestimo e
            where e.dataRetirada between :inicio and :fim
               or e.dataDevolucao between :inicio and :fim
            """)
    List<Emprestimo> buscarMovimentacao(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    // Empréstimos atrasados hoje: não devolvidos e com vencimento já passado.
    // Usado na parte de inadimplência dos relatórios.
    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    @Query("""
            select e from Emprestimo e
            where e.dataDevolucao is null and e.dataPrevistaDevolucao < :hoje
            order by e.dataPrevistaDevolucao, e.id
            """)
    List<Emprestimo> buscarEmAtraso(@Param("hoje") LocalDate hoje);
}
