package com.example.Backend_ev3.exception;


// Token manipulado, vencido o de tipo incorrecto -> HTTP 401
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}