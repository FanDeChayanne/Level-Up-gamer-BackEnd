package com.example.Backend_ev3.dto;

import java.time.LocalDateTime;

public record CanjeResponse(Long id, String beneficio, Integer puntosGastados, LocalDateTime fecha) {}
