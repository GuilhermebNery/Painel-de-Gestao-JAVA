package com.oxynhub.controller;

import com.oxynhub.dto.DashboardIndicadoresResponse;
import com.oxynhub.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Indicadores agregados para o painel gerencial")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/indicadores")
    @Operation(summary = "Obter KPIs e contagens por status e categoria")
    public ResponseEntity<DashboardIndicadoresResponse> obterIndicadores() {
        return ResponseEntity.ok(dashboardService.obterIndicadores());
    }
}
