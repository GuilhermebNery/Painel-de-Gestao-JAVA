package com.oxynhub.service;

import com.oxynhub.dto.CategoriaResponse;
import com.oxynhub.dto.UsuarioResponse;
import com.oxynhub.repository.CategoriaRepository;
import com.oxynhub.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public CatalogoService(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuariosAtivos() {
        return usuarioRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .map(UsuarioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAllByOrderByNomeAsc().stream()
                .map(CategoriaResponse::fromEntity)
                .toList();
    }
}
