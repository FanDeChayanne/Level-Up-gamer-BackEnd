package com.example.Backend_ev3.security;



import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.exception.TokenInvalidoException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final String CLAIM_TIPO = "type";
    private static final String TIPO_ACCESS = "access";
    private static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long accessExpMs;
    private final long refreshExpMs;

    // Los valores se leen de application.properties
    public JwtService(@Value("${app.jwt.secret}") String secreto,
                      @Value("${app.jwt.expiration-ms}") long accessExpMs,
                      @Value("${app.jwt.refresh-expiration-ms}") long refreshExpMs) {
        // Convierte el texto secreto en una clave HMAC-SHA (exige 32+ caracteres)
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.accessExpMs = accessExpMs;
        this.refreshExpMs = refreshExpMs;
    }

    public String generarAccessToken(Usuario u) {
        return construir(u, TIPO_ACCESS, accessExpMs);
    }

    public String generarRefreshToken(Usuario u) {
        return construir(u, TIPO_REFRESH, refreshExpMs);
    }

    public long getAccessExpSegundos() {
        return accessExpMs / 1000;
    }

    private String construir(Usuario u, String tipo, long duracionMs) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(u.getCorreo())                    // "quién es": el correo
                .claim("rol", u.getRol().name())           // dato extra útil para el frontend
                .claim(CLAIM_TIPO, tipo)                   // distingue access de refresh
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs)) // fecha de vencimiento
                .signWith(clave)                           // FIRMA: impide que alguien modifique el token
                .compact();
    }

    /**
     * Valida la firma y la fecha de vencimiento. Si el token fue alterado o venció,
     * la librería lanza JwtException y aquí la convertimos en TokenInvalidoException.
     */
    public Claims leerClaims(String token) {
        try {
            return Jwts.parser().verifyWith(clave).build()
                    .parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("Token inválido o expirado");
        }
    }

    public boolean esAccessToken(Claims claims) {
        return TIPO_ACCESS.equals(claims.get(CLAIM_TIPO, String.class));
    }

    public boolean esRefreshToken(Claims claims) {
        return TIPO_REFRESH.equals(claims.get(CLAIM_TIPO, String.class));
    }
}