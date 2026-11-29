package com.example.Backend_ev3.dto;


import com.example.Backend_ev3.entity.Rol;
import jakarta.validation.constraints.*;

// Lo usa el ADMIN para crear usuarios con cualquier rol
public record UsuarioRequest(
        @NotBlank String nombre,
        @NotBlank @Email String correo,
        @NotBlank @Size(min = 4, max = 10) String contrasena,
        String telefono,
        @NotNull(message = "El rol es obligatorio") Rol rol) {
}