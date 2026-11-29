package com.example.Backend_ev3.security;



import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.Backend_ev3.exception.TokenInvalidoException;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter { // se ejecuta una sola vez por petición

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. Leer el header "Authorization: Bearer <token>"
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7); // quita "Bearer "
            try {
                Claims claims = jwtService.leerClaims(token); // valida firma + vencimiento

                // 2. Solo se acepta un ACCESS token (un refresh token no sirve para llamar a la API)
                if (jwtService.esAccessToken(claims)
                        && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // 3. Se carga el usuario desde la BD: así, si lo desactivaron o le
                    //    cambiaron el rol, el efecto es inmediato aunque el token siga vigente.
                    UserDetails user = userDetailsService.loadUserByUsername(claims.getSubject());

                    if (user.isEnabled()) {
                        // 4. Se marca la petición como autenticada, con sus roles
                        var auth = new UsernamePasswordAuthenticationToken(
                                user, null, user.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (TokenInvalidoException | org.springframework.security.core.userdetails.UsernameNotFoundException e) {
                // Token malo: no se autentica. Más adelante Spring responderá 401
                // si el endpoint lo exigía.
                SecurityContextHolder.clearContext();
            }
        }

        // 5. Continuar con el siguiente filtro / el controlador
        chain.doFilter(request, response);
    }
}