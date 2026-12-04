package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.dto.ItemCarrito;
import com.dulceantojo.pasteleria.dto.ResumenCarrito;
import java.math.BigDecimal;
import java.util.List;

public interface CarritoService {

    void agregarPostre(Integer idPostre, int cantidad);

    void cambiarCantidad(Integer idPostre, int cantidad);

    void quitarPostre(Integer idPostre);

    List<ItemCarrito> listarItems();

    BigDecimal calcularSubtotal();

    ResumenCarrito construirResumen(BigDecimal subtotal);

    ResumenCarrito obtenerResumen();

    void vaciar();
}
