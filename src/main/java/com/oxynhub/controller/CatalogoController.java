package com.oxynhub.controller;

import com.oxynhub.dto.CategoriaResponse;
import com.oxynhub.dto.UsuarioResponse;
import com.oxynhub.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalogo", description = "Endpoints auxiliares de usuarios e categorias")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios ativos")
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        return ResponseEntity.ok(catalogoService.listarUsuariosAtivos());
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorias de chamados")
    public ResponseEntity<List<CategoriaResponse>> listarCategorias() {
        return ResponseEntity.ok(catalogoService.listarCategorias());
    }
}
