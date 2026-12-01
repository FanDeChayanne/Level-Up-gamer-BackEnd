package com.example.Backend_ev3.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // El correo es el "usuario" para iniciar sesión, por eso es único
    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    // OJO: aquí se guarda el HASH (BCrypt), nunca la contraseña en texto plano.
    // Largo 100 porque un hash BCrypt mide 60 caracteres.
    @Column(nullable = false, length = 100)
    private String contrasena;

    private String telefono;

    // EnumType.STRING guarda "ADMINISTRADOR" en vez de un número (0,1,2),
    // así no se rompe si después se reordena el enum.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    // Permite desactivar un usuario sin borrarlo
    @Column(nullable = false)
    private Boolean activo = true;

    //Puntos 
    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer puntos = 0;

    // Nivel dependiendo de la cantidad de puntos obtenida, no disminuye al canjear puntos
    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer puntosAcumulados = 0;
}