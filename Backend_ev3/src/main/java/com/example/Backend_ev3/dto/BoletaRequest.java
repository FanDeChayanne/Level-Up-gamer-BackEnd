package com.example.Backend_ev3.dto;



import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

// El cliente solo envía QUÉ compra. Precios y total los calcula el servidor.
public record BoletaRequest(
        @NotEmpty(message = "La compra debe tener al menos un producto")
        @Valid List<ItemRequest> items) {
}