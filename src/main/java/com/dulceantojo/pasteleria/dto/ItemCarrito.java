package com.dulceantojo.pasteleria.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class ItemCarrito implements Serializable {

    private final Integer idPostre;
    private final String nombre;
    private BigDecimal precioUnitario;
    private int cantidad;

    public ItemCarrito(Integer idPostre, String nombre, BigDecimal precioUnitario, int cantidad) {
        this.idPostre = idPostre;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Integer getIdPostre() { return idPostre; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
