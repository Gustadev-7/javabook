package javabook.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

// Repositório de livros. Interface sem implementação: o Spring Data cria uma quando a
// aplicação sobe. JpaRepository já traz save, findById, findAll e outros métodos.
public interface LivroRepository extends JpaRepository<Livro, Long> {

    // O Spring Data monta a consulta a partir deste nome.
    // "Containing" = o título contém o texto; "IgnoreCase" = sem diferenciar maiúsculas.
    // É a busca por título do RF06.
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    // "Existe algum livro com este ISBN?" Usado para impedir ISBN repetido no cadastro.
    boolean existsByIsbn(String isbn);

    // A fila e a disponibilidade deste livro são verificadas por uma transação de cada vez.
    // PESSIMISTIC_WRITE trava a linha do livro no banco até a transação terminar:
    // se dois pedidos mexerem no mesmo livro ao mesmo tempo, o segundo espera o primeiro.
    // "ParaCirculacao" é só um nome descritivo; o Spring lê apenas o "ById".
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Livro> findParaCirculacaoById(Long id);
}
