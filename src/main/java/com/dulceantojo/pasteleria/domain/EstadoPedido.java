package com.dulceantojo.pasteleria.domain;

public enum EstadoPedido {

    ACTIVO("Activo"),
    PAGADO("Pagado"),
    ANULADO("Anulado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoPedido desdeEtiqueta(String etiqueta) {
        for (EstadoPedido estado : values()) {
            if (estado.etiqueta.equals(etiqueta)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de pedido desconocido: " + etiqueta);
    }
}
