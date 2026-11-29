package com.example.Backend_ev3.dto;

public record DetalleResponse(Long productoId, String productoNombre, Integer cantidad,
                              Integer precioUnitario, Integer subtotal) {
}