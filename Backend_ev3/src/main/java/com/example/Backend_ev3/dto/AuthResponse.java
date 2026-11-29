package com.example.Backend_ev3.dto;


// Lo que recibe el frontend al iniciar sesión
public record AuthResponse(String accessToken,
                           String refreshToken,
                           String tokenType,      // siempre "Bearer"
                           long expiresInSeconds, // cuánto dura el access token
                           UsuarioResponse usuario) {
}