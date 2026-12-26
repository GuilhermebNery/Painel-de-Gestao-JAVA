package com.oxynhub.dto;

import com.oxynhub.model.Categoria;

public record CategoriaResponse(
        Long id,
        String nome,
        String descricao
) {
    public static CategoriaResponse fromEntity(Categoria categoria) {
        if (categoria == null) {
            return null;
        }
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}
