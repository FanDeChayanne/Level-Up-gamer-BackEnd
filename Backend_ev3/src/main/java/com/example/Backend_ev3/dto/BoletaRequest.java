package com.example.Backend_ev3.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record BoletaRequest(
        @NotEmpty(message = "La compra debe tener al menos un producto")
        @Valid List<ItemRequest> items,
        String metodoEnvio) {
}