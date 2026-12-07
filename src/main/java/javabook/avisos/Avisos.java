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

@Service
public class Avisos {

    private static final int DIAS_DE_ANTECEDENCIA = 2;

    private final EmprestimoRepository emprestimos;
    private final ReservaRepository reservas;

    // O agendador publica o mapa completo. As requisições leem a última versão pronta.
    private volatile Map<Long, List<Aviso>> porUsuario = Map.of();

    public Avisos(EmprestimoRepository emprestimos, ReservaRepository reservas) {
        this.emprestimos = emprestimos;
        this.reservas = reservas;
    }

    @Scheduled(fixedDelayString = "${javabook.avisos.intervalo-ms:60000}")
    @Transactional(readOnly = true)
    public void atualizar() {
        LocalDate hoje = LocalDate.now();
        LocalDate limiteLembrete = hoje.plusDays(DIAS_DE_ANTECEDENCIA);
        Map<Long, List<Aviso>> novosAvisos = new HashMap<>();

        for (Emprestimo emprestimo : emprestimos.findByDataDevolucaoIsNullOrderByIdAsc()) {
            List<Aviso> avisosDoLeitor = novosAvisos.computeIfAbsent(
                    emprestimo.getUsuario().getId(), id -> new ArrayList<>());
            Exemplar exemplar = emprestimo.getExemplar();
            LocalDate vencimento = emprestimo.getDataPrevistaDevolucao();

            avisosDoLeitor.add(criarAviso(Aviso.Tipo.EMPRESTIMO_CONFIRMADO, exemplar, vencimento));
            if (vencimento.isBefore(hoje)) {
                avisosDoLeitor.add(criarAviso(Aviso.Tipo.EMPRESTIMO_EM_ATRASO, exemplar, vencimento));
            } else if (!vencimento.isAfter(limiteLembrete)) {
                avisosDoLeitor.add(criarAviso(Aviso.Tipo.VENCIMENTO_PROXIMO, exemplar, vencimento));
            }
        }

        for (Reserva reserva : reservas.findBySituacaoOrderByIdAsc(SituacaoReserva.AGUARDANDO_RETIRADA)) {
            novosAvisos.computeIfAbsent(reserva.getUsuario().getId(), id -> new ArrayList<>())
                    .add(criarAviso(Aviso.Tipo.RESERVA_DISPONIVEL, reserva.getExemplar(), null));
        }

        // As listas prontas podem ser lidas por várias requisições sem serem alteradas.
        novosAvisos.replaceAll((id, lista) -> List.copyOf(lista));
        porUsuario = Map.copyOf(novosAvisos);
    }

    public List<Aviso> listarPara(Long usuarioId) {
        return porUsuario.getOrDefault(usuarioId, List.of());
    }

    private Aviso criarAviso(Aviso.Tipo tipo, Exemplar exemplar, LocalDate vencimento) {
        return new Aviso(tipo, exemplar.tituloDoLivro(), exemplar.getCodigo(), vencimento, tipo.mensagem());
    }
}
