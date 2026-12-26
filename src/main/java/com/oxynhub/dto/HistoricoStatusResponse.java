package com.oxynhub.dto;

import com.oxynhub.model.HistoricoStatus;
import com.oxynhub.model.StatusChamado;

import java.time.LocalDateTime;

public record HistoricoStatusResponse(
        Long id,
        StatusChamado statusAnterior,
        StatusChamado statusNovo,
        LocalDateTime dataAlteracao,
        String observacao
) {
    public static HistoricoStatusResponse fromEntity(HistoricoStatus historico) {
        return new HistoricoStatusResponse(
                historico.getId(),
                historico.getStatusAnterior(),
                historico.getStatusNovo(),
                historico.getDataAlteracao(),
                historico.getObservacao()
        );
    }
}
