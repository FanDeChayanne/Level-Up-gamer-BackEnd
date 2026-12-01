package com.example.Backend_ev3.dto;

import com.example.Backend_ev3.entity.Rol;
import com.example.Backend_ev3.entity.Usuario;

public record UsuarioResponse(Long id, String nombre, String correo, String telefono, Rol rol, Boolean activo,
                              Integer puntos, Integer puntosAcumulados, Integer nivel, Integer puntosSiguienteNivel) {

    public static final int PUNTOS_POR_NIVEL = 1000;

    public static UsuarioResponse de(Usuario u) {
        int nivel = u.getPuntosAcumulados() / PUNTOS_POR_NIVEL + 1;
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(), u.getTelefono(), u.getRol(),
                u.getActivo(), u.getPuntos(), u.getPuntosAcumulados(), nivel, nivel * PUNTOS_POR_NIVEL);
    }
}