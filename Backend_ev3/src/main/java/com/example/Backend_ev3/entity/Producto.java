package com.example.Backend_ev3.entity;

import org.hibernate.annotations.ManyToAny;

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

@Entity 
@Table(name = "producto")
@Getter @Setter 
@AllArgsConstructor @NoArgsConstructor 
public class Producto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 120)
    private String nombre;

    @Column (length = 500)
    private String descripcion;

    // precio en CLP (sin decimales)
    @Column (nullable = false)
    private Integer precio;

    @Column(nullable = false)
    private Integer stock;

    // nombre del archivo img
    private String imagen;
    

    // LAZY no cargara la categoria hasta que se necesite
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    
}
