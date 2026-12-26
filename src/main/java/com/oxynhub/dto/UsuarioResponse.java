package com.oxynhub.dto;

import com.oxynhub.model.Usuario;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String cargo,
        boolean ativo
) {
    public static UsuarioResponse fromEntity(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getCargo(),
                usuario.isAtivo()
        );
    }
}
