package com.example.Backend_ev3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Lo que el usuario puede editar de su propio perfil.
// No incluye correo, rol ni puntos esos no se pueden cambiar desde aquí.
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @Pattern(regexp = "^\\+?[0-9 ]{8,16}$", message = "Teléfono inválido. Ej: +56 9 1234 5678")
        String telefono) {
}