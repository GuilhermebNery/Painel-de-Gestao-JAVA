package com.oxynhub.dto;

import com.oxynhub.model.PrioridadeChamado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChamadoUpdateRequest(
        @NotBlank(message = "O titulo e obrigatorio.")
        @Size(max = 150, message = "O titulo deve ter no maximo 150 caracteres.")
        String titulo,

        @NotBlank(message = "A descricao e obrigatoria.")
        String descricao,

        @NotNull(message = "A prioridade e obrigatoria.")
        PrioridadeChamado prioridade,

        @Pattern(regexp = "^(\\d{5}-?\\d{3})?$", message = "CEP deve conter 8 digitos numericos.")
        String cep,

        @Size(max = 255, message = "O endereco completo deve ter no maximo 255 caracteres.")
        String enderecoCompleto,

        @NotNull(message = "A categoria e obrigatoria.")
        Long categoriaId,

        Long responsavelId
) {
}
