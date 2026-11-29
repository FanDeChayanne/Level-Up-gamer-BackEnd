
package com.example.Backend_ev3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.Backend_ev3.config.OpenApiConfig;
import com.example.Backend_ev3.dto.BoletaRequest;
import com.example.Backend_ev3.dto.BoletaResponse;
import com.example.Backend_ev3.dto.EstadoRequest;
import com.example.Backend_ev3.service.BoletaService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Gestión de compras y boletas de la tienda")
@SecurityRequirement (name = OpenApiConfig.ESQUEMA_JWT )
public class BoletaController {

    private final BoletaService boletaService;

    // Crear una compra: cualquier usuario autenticado.
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Crear una boleta",
            description = "Registra una compra asociada al usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la compra inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    })
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody BoletaRequest request,
                                                Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(boletaService.crear(auth.getName(), request));
    }

    // Lista de todas las órdenes: administrador y vendedor.
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Listar todas las boletas",
            description = "Devuelve todas las compras registradas. Solo ADMINISTRADOR y VENDEDOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de boletas obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "Sin permisos para consultar todas las boletas")
    })
    public List<BoletaResponse> listar() {
        return boletaService.listarTodas();
    }

    // Las compras del usuario que tiene la sesión iniciada.
    @GetMapping("/mis-boletas")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Listar mis boletas",
            description = "Devuelve las compras realizadas por el usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boletas del usuario obtenidas correctamente"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    })
    public List<BoletaResponse> misBoletas(Authentication auth) {
        return boletaService.listarDeUsuario(auth.getName());
    }

    // Detalle de una boleta: personal ve cualquiera; el cliente solo las suyas.
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Obtener una boleta por ID",
            description = "El administrador y vendedor pueden consultar cualquiera; el cliente solo las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "No tienes permiso para consultar esta boleta"),
            @ApiResponse(responseCode = "404", description = "La boleta no existe")
    })
    public BoletaResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean esPersonal = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR")
                        || a.getAuthority().equals("ROLE_VENDEDOR"));
        return boletaService.obtener(id, auth.getName(), esPersonal);
    }

    // Cambiar estado: solo administrador.
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Cambiar estado de una boleta",
            description = "Permite modificar el estado de una compra. Solo ADMINISTRADOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado de la boleta actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Estado inválido"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido"),
            @ApiResponse(responseCode = "403", description = "Sin permisos: se requiere rol ADMINISTRADOR"),
            @ApiResponse(responseCode = "404", description = "La boleta no existe")
    })
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return boletaService.cambiarEstado(id, request.estado());
    }
}
