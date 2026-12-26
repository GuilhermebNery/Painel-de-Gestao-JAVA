package com.oxynhub.dto;

import com.oxynhub.model.Chamado;
import com.oxynhub.model.PrioridadeChamado;
import com.oxynhub.model.StatusChamado;

import java.time.LocalDateTime;
import java.util.List;

public record ChamadoDetalheResponse(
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
        List<HistoricoStatusResponse> historicoStatus
) {
    public static ChamadoDetalheResponse fromEntity(Chamado chamado) {
        List<HistoricoStatusResponse> historico = chamado.getHistoricos().stream()
                .map(HistoricoStatusResponse::fromEntity)
                .toList();

        return new ChamadoDetalheResponse(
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
                historico
        );
    }
}
