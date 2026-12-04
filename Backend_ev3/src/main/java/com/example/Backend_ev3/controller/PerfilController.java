package com.example.Backend_ev3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Backend_ev3.config.OpenApiConfig;
import com.example.Backend_ev3.dto.PerfilRequest;
import com.example.Backend_ev3.dto.UsuarioResponse;
import com.example.Backend_ev3.service.UsuarioService;

@RestController
@RequestMapping("/api/v1/usuarios/me")
@RequiredArgsConstructor
@Tag(name = "Perfil", description = "Datos del usuario autenticado")
@SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
public class PerfilController {

    private final UsuarioService usuarioService;

    // Cualquier usuario autenticado puede editar SU perfil
    // (anyRequest().authenticated())
    @PutMapping
    @Operation(summary = "Actualizar mi perfil", description = "Modifica nombre y teléfono del usuario autenticado. El correo, rol y puntos no se pueden cambiar aquí.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    })
    public UsuarioResponse actualizar(Authentication auth, @Valid @RequestBody PerfilRequest request) {
        return usuarioService.actualizarPerfil(auth.getName(), request);
    }
}