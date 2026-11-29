package com.example.Backend_ev3.dto;

public record ProductoResponse(Long id, String nombre, String descripcion, Integer precio,
                               Integer stock, String imagen, Long categoriaId, String categoriaNombre) {
}