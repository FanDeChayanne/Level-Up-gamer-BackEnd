package com.example.Backend_ev3.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table (name = "beneficio")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor 
public class Beneficio {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false, unique = true, length = 100)
    private String nombre;

    @Column (nullable = false)
    private Integer costo;               // en puntos

    @Column (nullable = false)
    private Boolean activo = true;
}