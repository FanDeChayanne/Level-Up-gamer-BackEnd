package com.example.Backend_ev3.exception;

import java.time.LocalDateTime;
import java.util.Map;

// "detalles" se usa solo en errores de validación (campo -> mensaje)
public record ErrorResponse(LocalDateTime fecha, int status, String mensaje, Map<String, String> detalles) {
}