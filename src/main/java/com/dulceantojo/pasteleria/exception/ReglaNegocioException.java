package com.dulceantojo.pasteleria.exception;

/** Error de regla de negocio con mensaje apto para mostrar al usuario. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
