package com.example.Backend_ev3.dto;

import com.example.Backend_ev3.entity.Rol;

// Fíjate: NO incluye la contraseña
public record UsuarioResponse(Long id, String nombre, String correo, String telefono, Rol rol, Boolean activo) {
}
