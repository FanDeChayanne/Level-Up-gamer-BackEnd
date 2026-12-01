package com.example.Backend_ev3.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Backend_ev3.config.OpenApiConfig;
import com.example.Backend_ev3.dto.BeneficioResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import com.example.Backend_ev3.dto.CanjeResponse;
import com.example.Backend_ev3.service.BeneficioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/beneficios")
@RequiredArgsConstructor
@Tag(name = "Beneficios", description = "Canje de puntos LevelUp por beneficios")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
public class BeneficioController {

    private final BeneficioService beneficioService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar beneficios disponibles con su costo en puntos")
    public List<BeneficioResponse> listar() {
        return beneficioService.listar();
    }

    @PostMapping("/{id}/canjear")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Canjear un beneficio", description = "Descuenta el costo del saldo. El costo lo define el servidor. Solo CLIENTE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Canje realizado"),
            @ApiResponse(responseCode = "400", description = "Puntos insuficientes"),
            @ApiResponse(responseCode = "403", description = "Solo clientes pueden canjear"),
            @ApiResponse(responseCode = "404", description = "Beneficio no disponible")
    })
    public ResponseEntity<CanjeResponse> canjear(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(beneficioService.canjear(auth.getName(), id));
    }

    @GetMapping("/mis-canjes")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Historial de mis canjes")
    public List<CanjeResponse> misCanjes(Authentication auth) {
        return beneficioService.misCanjes(auth.getName());
    }
}
