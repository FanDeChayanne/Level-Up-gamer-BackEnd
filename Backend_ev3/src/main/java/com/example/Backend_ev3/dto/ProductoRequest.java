package com.example.Backend_ev3.dto;

import jakarta.validation.constraints.*;

public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120) String nombre,

        @Size(max = 500) String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0") Integer precio,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock,

        String imagen,

        @NotNull(message = "La categoría es obligatoria") Long categoriaId) {
}
