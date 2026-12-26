package com.oxynhub.dto;

import com.oxynhub.model.StatusChamado;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoStatusUpdateRequest(
        @NotNull(message = "O novo status e obrigatorio.")
        StatusChamado status,

        @Size(max = 500, message = "A observacao deve ter no maximo 500 caracteres.")
        String observacao
) {
}
