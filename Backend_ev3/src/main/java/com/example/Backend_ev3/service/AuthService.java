package com.example.Backend_ev3.service;




import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.example.Backend_ev3.dto.AuthResponse;
import com.example.Backend_ev3.dto.LoginRequest;
import com.example.Backend_ev3.dto.UsuarioResponse;
import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.exception.TokenInvalidoException;
import com.example.Backend_ev3.repository.UsuarioRepository;
import com.example.Backend_ev3.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        // Spring compara la clave con el hash BCrypt. Si falla, lanza una
        // AuthenticationException que el GlobalExceptionHandler convierte en 401.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));

        Usuario usuario = usuarioRepository.findByCorreo(request.correo()).orElseThrow();
        return construirRespuesta(usuario);
    }

    // Renovación: se entrega un refresh token y se recibe un par nuevo de tokens
    public AuthResponse refrescar(String refreshToken) {
        Claims claims = jwtService.leerClaims(refreshToken); // valida firma y vencimiento

        if (!jwtService.esRefreshToken(claims)) {
            throw new TokenInvalidoException("El token entregado no es un refresh token");
        }

        Usuario usuario = usuarioRepository.findByCorreo(claims.getSubject())
                .orElseThrow(() -> new TokenInvalidoException("Usuario no encontrado"));

        if (!usuario.getActivo()) {
            throw new TokenInvalidoException("Usuario desactivado");
        }
        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario u) {
        return new AuthResponse(
                jwtService.generarAccessToken(u),
                jwtService.generarRefreshToken(u),
                "Bearer",
                jwtService.getAccessExpSegundos(),
                new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(),
                        u.getTelefono(), u.getRol(), u.getActivo()));
    }
}