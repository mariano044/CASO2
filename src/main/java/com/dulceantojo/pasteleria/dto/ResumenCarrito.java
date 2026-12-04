package com.dulceantojo.pasteleria.dto;

import java.math.BigDecimal;

public class ResumenCarrito {

    private final BigDecimal subtotal;
    private final BigDecimal impuesto;
    private final BigDecimal envio;
    private final BigDecimal total;

    public ResumenCarrito(BigDecimal subtotal, BigDecimal impuesto, BigDecimal envio, BigDecimal total) {
        this.subtotal = subtotal;
        this.impuesto = impuesto;
        this.envio = envio;
        this.total = total;
    }

    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getImpuesto() { return impuesto; }
    public BigDecimal getEnvio() { return envio; }
    public BigDecimal getTotal() { return total; }
}
