package com.example.Backend_ev3.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Backend_ev3.entity.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Lo usará el login y Spring Security para buscar al usuario por su correo
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
}