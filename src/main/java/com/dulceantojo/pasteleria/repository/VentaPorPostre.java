package com.dulceantojo.pasteleria.repository;

import java.math.BigDecimal;

/** Proyección del reporte de ventas por postre. */
public interface VentaPorPostre {

    String getNombre();

    Long getUnidades();

    BigDecimal getMonto();
}
