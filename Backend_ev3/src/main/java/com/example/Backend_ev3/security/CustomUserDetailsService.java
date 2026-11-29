package com.example.Backend_ev3.security;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.Backend_ev3.entity.Usuario;
import com.example.Backend_ev3.repository.UsuarioRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    // "username" en nuestro sistema es el correo
    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return org.springframework.security.core.userdetails.User.builder()
                .username(u.getCorreo())
                .password(u.getContrasena())            // el hash BCrypt
                // Spring exige el prefijo ROLE_ para que hasRole('ADMINISTRADOR') funcione
                .authorities("ROLE_" + u.getRol().name())
                .disabled(!u.getActivo())               // usuario desactivado no puede entrar
                .build();
    }
}