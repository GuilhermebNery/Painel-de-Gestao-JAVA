package com.oxynhub.controller;

import com.oxynhub.client.ViaCepClient;
import com.oxynhub.dto.EnderecoCepResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cep")
@Tag(name = "CEP", description = "Consulta de endereco via API externa ViaCEP com fallback")
public class CepController {

    private final ViaCepClient viaCepClient;

    public CepController(ViaCepClient viaCepClient) {
        this.viaCepClient = viaCepClient;
    }

    @GetMapping("/{cep}")
    @Operation(summary = "Consultar endereco por CEP via ViaCEP")
    public ResponseEntity<EnderecoCepResponse> consultarCep(@PathVariable String cep) {
        return ResponseEntity.ok(viaCepClient.buscarEnderecoPorCep(cep));
    }
}
