package com.oxynhub.scheduler;

import com.oxynhub.model.Chamado;
import com.oxynhub.model.StatusChamado;
import com.oxynhub.repository.ChamadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ChamadoAtrasoScheduler {

    private static final Logger log = LoggerFactory.getLogger(ChamadoAtrasoScheduler.class);

    private final ChamadoRepository chamadoRepository;
    private final long atrasoMinutos;

    public ChamadoAtrasoScheduler(
            ChamadoRepository chamadoRepository,
            @Value("${oxynhub.chamados.atraso-minutos:5}") long atrasoMinutos
    ) {
        this.chamadoRepository = chamadoRepository;
        this.atrasoMinutos = atrasoMinutos;
    }

    /**
     * Verifica periodicamente chamados EM_ANDAMENTO sem atualizacao acima do limite
     * configurado e sinaliza como atrasados.
     */
    @Scheduled(fixedDelayString = "${oxynhub.chamados.verificacao-intervalo-ms:60000}")
    @Transactional
    public void verificarChamadosAtrasados() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(atrasoMinutos);
        List<Chamado> chamadosPendentes = chamadoRepository
                .findByStatusAndAtrasadoFalseAndDataAtualizacaoBefore(StatusChamado.EM_ANDAMENTO, limite);

        if (chamadosPendentes.isEmpty()) {
            log.info("[Scheduler] Nenhum chamado EM_ANDAMENTO excedeu o limite de {} minuto(s).", atrasoMinutos);
            return;
        }

        chamadosPendentes.forEach(chamado -> chamado.setAtrasado(true));
        chamadoRepository.saveAll(chamadosPendentes);

        log.warn("[Scheduler] {} chamado(s) marcado(s) como ATRASADO (sem atualizacao ha mais de {} min): {}",
                chamadosPendentes.size(),
                atrasoMinutos,
                chamadosPendentes.stream().map(Chamado::getId).toList());
    }
}
