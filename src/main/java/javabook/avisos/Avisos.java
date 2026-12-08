package javabook.avisos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javabook.catalogo.Exemplar;
import javabook.circulacao.Emprestimo;
import javabook.circulacao.EmprestimoRepository;
import javabook.circulacao.Reserva;
import javabook.circulacao.ReservaRepository;
import javabook.circulacao.SituacaoReserva;

// Serviço que gera os avisos dos leitores (RF12) em segundo plano.
// Aqui aparece o conceito de threads (Unidade 11): o método atualizar() roda numa thread
// do agendador do Spring, enquanto as threads dos pedidos HTTP leem os avisos prontos.
@Service
public class Avisos {

    // O lembrete de vencimento começa 2 dias antes da data prevista.
    private static final int DIAS_DE_ANTECEDENCIA = 2;

    private final EmprestimoRepository emprestimos;
    private final ReservaRepository reservas;

    // O agendador publica o mapa completo. As requisições leem a última versão pronta.
    // Map<Long, List<Aviso>>: para cada ID de leitor, a lista de avisos dele.
    // volatile garante que, quando a thread do agendador troca o mapa, todas as outras
    // threads passam a ver o mapa novo, e não uma versão antiga guardada na memória delas.
    private volatile Map<Long, List<Aviso>> porUsuario = Map.of();

    public Avisos(EmprestimoRepository emprestimos, ReservaRepository reservas) {
        this.emprestimos = emprestimos;
        this.reservas = reservas;
    }

    // @Scheduled: o Spring chama este método sozinho, de tempos em tempos.
    // fixedDelay = espera o intervalo DEPOIS de cada execução terminar.
    // O intervalo vem da configuração javabook.avisos.intervalo-ms; se não houver,
    // usa 60000 milissegundos (1 minuto).
    @Scheduled(fixedDelayString = "${javabook.avisos.intervalo-ms:60000}")
    @Transactional(readOnly = true)
    public void atualizar() {
        LocalDate hoje = LocalDate.now();
        LocalDate limiteLembrete = hoje.plusDays(DIAS_DE_ANTECEDENCIA);
        // Monta um mapa NOVO do zero, sem mexer no que as requisições estão lendo.
        Map<Long, List<Aviso>> novosAvisos = new HashMap<>();

        // Avisos dos empréstimos ainda não devolvidos.
        for (Emprestimo emprestimo : emprestimos.findByDataDevolucaoIsNullOrderByIdAsc()) {
            // computeIfAbsent: pega a lista do leitor; se ainda não existir, cria uma vazia.
            List<Aviso> avisosDoLeitor = novosAvisos.computeIfAbsent(
                    emprestimo.getUsuario().getId(), id -> new ArrayList<>());
            Exemplar exemplar = emprestimo.getExemplar();
            LocalDate vencimento = emprestimo.getDataPrevistaDevolucao();

            // Todo empréstimo em andamento gera a confirmação.
            avisosDoLeitor.add(criarAviso(Aviso.Tipo.EMPRESTIMO_CONFIRMADO, exemplar, vencimento));
            // Vencimento antes de hoje: atrasado.
            if (vencimento.isBefore(hoje)) {
                avisosDoLeitor.add(criarAviso(Aviso.Tipo.EMPRESTIMO_EM_ATRASO, exemplar, vencimento));
            // Vence hoje ou nos próximos 2 dias: lembrete.
            } else if (!vencimento.isAfter(limiteLembrete)) {
                avisosDoLeitor.add(criarAviso(Aviso.Tipo.VENCIMENTO_PROXIMO, exemplar, vencimento));
            }
        }

        // Avisos de cópias separadas esperando a retirada pelo leitor da vez.
        for (Reserva reserva : reservas.findBySituacaoOrderByIdAsc(SituacaoReserva.AGUARDANDO_RETIRADA)) {
            novosAvisos.computeIfAbsent(reserva.getUsuario().getId(), id -> new ArrayList<>())
                    .add(criarAviso(Aviso.Tipo.RESERVA_DISPONIVEL, reserva.getExemplar(), null));
        }

        // As listas prontas podem ser lidas por várias requisições sem serem alteradas.
        // List.copyOf e Map.copyOf criam cópias que não podem ser modificadas.
        novosAvisos.replaceAll((id, lista) -> List.copyOf(lista));
        // Uma única troca de referência publica tudo de uma vez: quem lê vê o mapa antigo
        // inteiro ou o novo inteiro, nunca um mapa pela metade.
        porUsuario = Map.copyOf(novosAvisos);
    }

    // Chamado pelo controller. getOrDefault: se o leitor não tiver avisos, devolve lista vazia.
    public List<Aviso> listarPara(Long usuarioId) {
        return porUsuario.getOrDefault(usuarioId, List.of());
    }

    private Aviso criarAviso(Aviso.Tipo tipo, Exemplar exemplar, LocalDate vencimento) {
        return new Aviso(tipo, exemplar.tituloDoLivro(), exemplar.getCodigo(), vencimento, tipo.mensagem());
    }
}
