package com.example.Backend_ev3.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoRequest(@NotBlank(message = "El estado es obligatorio") String estado) {
}
