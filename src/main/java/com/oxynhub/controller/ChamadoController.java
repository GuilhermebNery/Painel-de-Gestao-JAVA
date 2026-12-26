package com.oxynhub.controller;

import com.oxynhub.dto.ChamadoCreateRequest;
import com.oxynhub.dto.ChamadoDetalheResponse;
import com.oxynhub.dto.ChamadoResponse;
import com.oxynhub.dto.ChamadoStatusUpdateRequest;
import com.oxynhub.dto.ChamadoUpdateRequest;
import com.oxynhub.model.PrioridadeChamado;
import com.oxynhub.model.StatusChamado;
import com.oxynhub.service.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chamados")
@Tag(name = "Chamados", description = "Endpoints para gerenciamento de chamados internos")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @PostMapping
    @Operation(summary = "Criar um novo chamado")
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody ChamadoCreateRequest request) {
        ChamadoResponse response = chamadoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar chamados com filtros opcionais de status e prioridade")
    public ResponseEntity<List<ChamadoResponse>> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) PrioridadeChamado prioridade
    ) {
        return ResponseEntity.ok(chamadoService.listar(status, prioridade));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar chamado por ID incluindo historico de status")
    public ResponseEntity<ChamadoDetalheResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(chamadoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar dados de um chamado existente")
    public ResponseEntity<ChamadoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ChamadoUpdateRequest request
    ) {
        return ResponseEntity.ok(chamadoService.atualizar(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar status de um chamado e registrar auditoria")
    public ResponseEntity<ChamadoResponse> alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChamadoStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(chamadoService.alterarStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir um chamado")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        chamadoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
