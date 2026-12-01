package com.example.Backend_ev3.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boleta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Se asigna automáticamente al crear la boleta (ver @PrePersist abajo)
    @Column(nullable = false)
    private LocalDateTime fecha;

    // Mismo estado que usa tu frontend, ej: "en_camino"
    @Column(nullable = false, length = 30)
    private String estado;

    // Total de la compra en CLP. Lo calcula el servicio, nunca el cliente.
    @Column(nullable = false)
    private Integer total;

    // Desglose del total (lo calcula el servicio)
    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer subtotal = 0;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer descuento = 0;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer envio = 0;

    @Column(length = 20)
    private String metodoEnvio;

    // Quién hizo la compra
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // Una boleta tiene muchos detalles.
    // cascade ALL: al guardar la boleta se guardan sus detalles automáticamente.
    // orphanRemoval: si se quita un detalle de la lista, se borra de la BD.
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    @PrePersist
    void alCrear() {
        if (fecha == null)
            fecha = LocalDateTime.now();
        if (estado == null)
            estado = "pendiente";
    }

    // Método de ayuda: mantiene los dos lados de la relación sincronizados
    public void agregarDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }
}