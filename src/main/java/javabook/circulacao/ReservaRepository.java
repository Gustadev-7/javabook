package javabook.circulacao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

// Repositório de reservas. Todas as consultas são montadas pelo nome do método.
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // "Este leitor já tem uma reserva pendente deste livro?"
    // "SituacaoIn" aceita uma coleção: a situação pode ser qualquer uma da lista.
    // Usado para impedir que o mesmo leitor entre duas vezes na fila do mesmo livro.
    boolean existsByUsuarioIdAndLivroIdAndSituacaoIn(
            Long usuarioId, Long livroId, Collection<SituacaoReserva> situacoes);

    // "Alguém está esperando este livro?" Usado para bloquear a renovação (RF09).
    boolean existsByLivroIdAndSituacaoIn(Long livroId, Collection<SituacaoReserva> situacoes);

    // O banco retorna a primeira reserva em espera, usando o ID para desempatar horários iguais.
    // É aqui que a fila funciona como FIFO: "First" + "OrderByFeitaEmAsc" = a mais antiga.
    Optional<Reserva> findFirstByLivroIdAndSituacaoOrderByFeitaEmAscIdAsc(
            Long livroId, SituacaoReserva situacao);

    // Encontra a reserva para a qual uma cópia foi separada.
    // Usado na retirada, para conferir se quem está retirando é o leitor da vez.
    Optional<Reserva> findByExemplarIdAndSituacao(Long exemplarId, SituacaoReserva situacao);

    // Todas as reservas numa situação. Usado pelos avisos (RESERVA_DISPONIVEL).
    // @EntityGraph carrega usuário, cópia e livro na mesma consulta, em vez de fazer
    // uma consulta extra ao banco para cada reserva.
    @EntityGraph(attributePaths = {"usuario", "exemplar", "exemplar.livro"})
    List<Reserva> findBySituacaoOrderByIdAsc(SituacaoReserva situacao);
}
