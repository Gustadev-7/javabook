package javabook.catalogo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    // O Spring Data monta a consulta a partir deste nome.
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    boolean existsByIsbn(String isbn);
}