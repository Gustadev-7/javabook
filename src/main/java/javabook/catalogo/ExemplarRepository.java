package javabook.catalogo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Repositório de exemplares (as cópias físicas).
public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    // Pelo nome deste método, o Spring Data gera a consulta do código.
    // Impede duas cópias com o mesmo código, como "JB-0001".
    boolean existsByCodigo(String codigo);

    // Encontra a cópia pelo código informado no empréstimo.
    Optional<Exemplar> findByCodigo(String codigo);

    // Consulta escrita à mão em JPQL, a linguagem de consulta do JPA.
    // Parece SQL, mas usa nomes de classes e atributos Java, não de tabelas.
    // Devolve só o ID do livro da cópia, usado para travar o livro antes do empréstimo.
    // :codigo é preenchido com o parâmetro marcado com @Param("codigo").
    @Query("select e.livro.id from Exemplar e where e.codigo = :codigo")
    Optional<Long> buscarLivroIdPorCodigo(@Param("codigo") String codigo);
}
