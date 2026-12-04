package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.dto.CarritoSesion;
import com.dulceantojo.pasteleria.dto.ItemCarrito;
import com.dulceantojo.pasteleria.dto.ResumenCarrito;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.service.CarritoService;
import com.dulceantojo.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoServiceImpl implements CarritoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final CarritoSesion carritoSesion;
    private final PostreRepository postreRepository;
    private final ParametroService parametroService;

    public CarritoServiceImpl(CarritoSesion carritoSesion,
                              PostreRepository postreRepository,
                              ParametroService parametroService) {
        this.carritoSesion = carritoSesion;
        this.postreRepository = postreRepository;
        this.parametroService = parametroService;
    }

    @Override
    @Transactional(readOnly = true)
    public void agregarPostre(Integer idPostre, int cantidad) {
        validarCantidad(cantidad);
        Postre postre = obtenerPostreVigente(idPostre);
        ItemCarrito itemExistente = carritoSesion.getItems().get(idPostre);
        int cantidadTotal = cantidad + (itemExistente == null ? 0 : itemExistente.getCantidad());
        validarExistencias(postre, cantidadTotal);

        if (itemExistente == null) {
            carritoSesion.getItems().put(idPostre,
                    new ItemCarrito(idPostre, postre.getNombre(), postre.getPrecio(), cantidadTotal));
        } else {
            itemExistente.setCantidad(cantidadTotal);
            itemExistente.setPrecioUnitario(postre.getPrecio());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void cambiarCantidad(Integer idPostre, int cantidad) {
        ItemCarrito item = carritoSesion.getItems().get(idPostre);
        if (item == null) {
            throw new ReglaNegocioException("El postre no está en el carrito.");
        }
        validarCantidad(cantidad);
        validarExistencias(obtenerPostreVigente(idPostre), cantidad);
        item.setCantidad(cantidad);
    }

    @Override
    public void quitarPostre(Integer idPostre) {
        carritoSesion.getItems().remove(idPostre);
    }

    @Override
    public List<ItemCarrito> listarItems() {
        return new ArrayList<>(carritoSesion.getItems().values());
    }

    @Override
    public BigDecimal calcularSubtotal() {
        return carritoSesion.getItems().values().stream()
                .map(ItemCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public ResumenCarrito construirResumen(BigDecimal subtotal) {
        BigDecimal porcentajeIva = parametroService.obtenerValorNumerico(ParametroService.CLAVE_IVA);
        BigDecimal impuesto = subtotal.multiply(porcentajeIva).divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal envio = subtotal.signum() > 0
                ? parametroService.obtenerValorNumerico(ParametroService.CLAVE_ENVIO)
                : BigDecimal.ZERO;
        BigDecimal total = subtotal.add(impuesto).add(envio);
        return new ResumenCarrito(subtotal, impuesto, envio, total);
    }

    @Override
    public ResumenCarrito obtenerResumen() {
        return construirResumen(calcularSubtotal());
    }

    @Override
    public void vaciar() {
        carritoSesion.getItems().clear();
    }

    private void validarCantidad(int cantidad) {
        if (cantidad < 1) {
            throw new ReglaNegocioException("La cantidad debe ser al menos 1.");
        }
    }

    private Postre obtenerPostreVigente(Integer idPostre) {
        Postre postre = postreRepository.findById(idPostre)
                .orElseThrow(() -> new ReglaNegocioException("El postre solicitado no existe."));
        if (!postre.isActivo()) {
            throw new ReglaNegocioException("El postre «" + postre.getNombre() + "» ya no está disponible.");
        }
        return postre;
    }

    private void validarExistencias(Postre postre, int cantidadSolicitada) {
        if (cantidadSolicitada > postre.getExistencias()) {
            throw new ReglaNegocioException("Solo quedan " + postre.getExistencias()
                    + " unidades de «" + postre.getNombre() + "».");
        }
    }
}
