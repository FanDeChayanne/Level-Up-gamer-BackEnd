package com.example.Backend_ev3.dto;


import jakarta.validation.constraints.*;

// Mismas reglas que tu frontend: contraseña de 4 a 10 caracteres
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo inválido") String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String contrasena) {
}