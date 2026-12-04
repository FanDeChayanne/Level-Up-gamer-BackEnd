package com.example.Backend_ev3.entity;

import com.example.Backend_ev3.exception.ReglaNegocioException;

// Métodos de envío y su costo, el precio lo define el servidor
public enum MetodoEnvio {
    ESTANDAR("estandar", 0),
    EXPRESS("express", 4990),
    MISMO_DIA("mismo-dia", 9990);

    private final String codigo;
    private final int precio;

    MetodoEnvio(String codigo, int precio) {
        this.codigo = codigo;
        this.precio = precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getPrecio() {
        return precio;
    }

    // Si no se envía método, se usa el estándar; si es desconocido, 400
    public static MetodoEnvio desdeCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return ESTANDAR;
        for (MetodoEnvio m : values()) {
            if (m.codigo.equals(codigo)) return m;
        }
        throw new ReglaNegocioException("Método de envío inválido: " + codigo);
    }
}