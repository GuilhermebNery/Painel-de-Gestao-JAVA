package com.oxynhub.dto;

import java.util.List;

public record DashboardIndicadoresResponse(
        long totalChamados,
        long emAndamento,
        long concluidos,
        long atrasados,
        List<ContagemItemResponse> porStatus,
        List<ContagemItemResponse> porCategoria
) {
}
