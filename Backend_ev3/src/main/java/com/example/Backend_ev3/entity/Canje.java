package com.example.Backend_ev3.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table (name = "canje")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor 
public class Canje {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "beneficio_id")
    private Beneficio beneficio;

    // Costo congelado: si cambia el precio, el historial no se altera
    @Column (nullable = false)
    private Integer puntosGastados;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
}