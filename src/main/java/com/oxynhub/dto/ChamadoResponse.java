package com.oxynhub.dto;

import com.oxynhub.model.Chamado;
import com.oxynhub.model.PrioridadeChamado;
import com.oxynhub.model.StatusChamado;

import java.time.LocalDateTime;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        StatusChamado status,
        PrioridadeChamado prioridade,
        String cep,
        String enderecoCompleto,
        boolean atrasado,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao,
        CategoriaResponse categoria,
        UsuarioResponse responsavel,
        String avisoIntegracao
) {
    public static ChamadoResponse fromEntity(Chamado chamado) {
        return fromEntity(chamado, null);
    }

    public static ChamadoResponse fromEntity(Chamado chamado, String avisoIntegracao) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getStatus(),
                chamado.getPrioridade(),
                chamado.getCep(),
                chamado.getEnderecoCompleto(),
                chamado.isAtrasado(),
                chamado.getDataCriacao(),
                chamado.getDataAtualizacao(),
                CategoriaResponse.fromEntity(chamado.getCategoria()),
                UsuarioResponse.fromEntity(chamado.getResponsavel()),
                avisoIntegracao
        );
    }
}
