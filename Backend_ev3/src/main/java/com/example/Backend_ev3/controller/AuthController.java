package com.example.Backend_ev3.controller;




import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.Backend_ev3.config.OpenApiConfig;
import com.example.Backend_ev3.dto.AuthResponse;
import com.example.Backend_ev3.dto.LoginRequest;
import com.example.Backend_ev3.dto.RefreshRequest;
import com.example.Backend_ev3.dto.RegistroRequest;
import com.example.Backend_ev3.dto.UsuarioResponse;
import com.example.Backend_ev3.repository.UsuarioRepository;
import com.example.Backend_ev3.service.AuthService;
import com.example.Backend_ev3.service.UsuarioService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login, registro y renovación de tokens JWT")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve access token y refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // Registro público: siempre crea un usuario con rol CLIENTE
    @PostMapping("/registro")
    @Operation(summary = "Registrar un cliente")
    public ResponseEntity<UsuarioResponse> registro(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrarCliente(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens", description = "Recibe un refresh token válido y entrega un par nuevo")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refrescar(request.refreshToken());
    }

    // El frontend lo usa al recargar la página para recuperar los datos del usuario logueado
    @GetMapping("/me")
    @SecurityRequirement(name = OpenApiConfig.ESQUEMA_JWT)
    @Operation(summary = "Datos del usuario autenticado")
    public UsuarioResponse me(Authentication auth) {
        var u = usuarioRepository.findByCorreo(auth.getName()).orElseThrow();
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(),
                u.getTelefono(), u.getRol(), u.getActivo());
    }
}