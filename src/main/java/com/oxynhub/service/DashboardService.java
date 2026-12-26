package com.oxynhub.service;

import com.oxynhub.dto.ContagemItemResponse;
import com.oxynhub.dto.DashboardIndicadoresResponse;
import com.oxynhub.model.StatusChamado;
import com.oxynhub.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ChamadoRepository chamadoRepository;

    public DashboardService(ChamadoRepository chamadoRepository) {
        this.chamadoRepository = chamadoRepository;
    }

    @Transactional(readOnly = true)
    public DashboardIndicadoresResponse obterIndicadores() {
        Map<StatusChamado, Long> mapaStatus = new EnumMap<>(StatusChamado.class);
        for (StatusChamado status : StatusChamado.values()) {
            mapaStatus.put(status, 0L);
        }

        for (Object[] row : chamadoRepository.contarChamadosPorStatus()) {
            StatusChamado status = (StatusChamado) row[0];
            long quantidade = ((Number) row[1]).longValue();
            mapaStatus.put(status, quantidade);
        }

        List<ContagemItemResponse> porStatus = mapaStatus.entrySet().stream()
                .map(entry -> new ContagemItemResponse(entry.getKey().name(), entry.getValue()))
                .toList();

        List<ContagemItemResponse> porCategoria = chamadoRepository.contarChamadosPorCategoria().stream()
                .map(row -> new ContagemItemResponse((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        long totalChamados = mapaStatus.values().stream().mapToLong(Long::longValue).sum();
        long emAndamento = mapaStatus.getOrDefault(StatusChamado.EM_ANDAMENTO, 0L);
        long concluidos = mapaStatus.getOrDefault(StatusChamado.CONCLUIDO, 0L);
        long atrasados = chamadoRepository.countByAtrasadoTrue();

        return new DashboardIndicadoresResponse(
                totalChamados,
                emAndamento,
                concluidos,
                atrasados,
                porStatus,
                porCategoria
        );
    }
}
