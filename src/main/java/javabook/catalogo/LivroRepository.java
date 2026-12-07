package javabook.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    // O Spring Data monta a consulta a partir deste nome.
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    boolean existsByIsbn(String isbn);

    // A fila e a disponibilidade deste livro são verificadas por uma transação de cada vez.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Livro> findParaCirculacaoById(Long id);
}
