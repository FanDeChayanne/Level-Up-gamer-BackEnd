package com.example.Backend_ev3.entity;

import  jakarta.persistence.*;
import  lombok.*;

@Entity 
@Table(name = "categoria")
@Getter @Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class Categoria {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY) //Id
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private  String nombre;
    
}
