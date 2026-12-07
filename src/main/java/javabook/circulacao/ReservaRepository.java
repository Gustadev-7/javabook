package javabook.circulacao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    boolean existsByUsuarioIdAndLivroIdAndSituacaoIn(
            Long usuarioId, Long livroId, Collection<SituacaoReserva> situacoes);

    boolean existsByLivroIdAndSituacaoIn(Long livroId, Collection<SituacaoReserva> situacoes);

    // O banco retorna a primeira reserva em espera, usando o ID para desempatar horários iguais.
    Optional<Reserva> findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc(
            Long livroId, SituacaoReserva situacao);

    Optional<Reserva> findByExemplarIdAndSituacao(Long exemplarId, SituacaoReserva situacao);

    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    List<Reserva> findBySituacaoOrderByIdAsc(SituacaoReserva situacao);
}
