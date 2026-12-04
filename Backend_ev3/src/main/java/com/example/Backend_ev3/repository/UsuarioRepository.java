package com.example.Backend_ev3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.Backend_ev3.entity.Usuario;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Lo usará el login y Spring Security para buscar al usuario por su correo
    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);


    //Este bloque evita que se puedan realizar 2 canjes simultaneamentes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.correo = :correo")
    Optional<Usuario> buscarParaActualizar(@Param("correo") String correo);
}