package com.example.Backend_ev3.dto;


import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(Long id, LocalDateTime fecha, String estado, Integer total,
                             Long usuarioId, String usuarioNombre, List<DetalleResponse> detalles,
                             Integer puntosGanados, Integer subtotal, Integer descuento,
                             Integer envio, String metodoEnvio) {}