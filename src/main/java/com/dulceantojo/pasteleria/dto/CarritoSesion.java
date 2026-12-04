package com.dulceantojo.pasteleria.dto;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** Contenedor del carrito: vive en la sesión HTTP del cliente. La lógica está en CarritoService. */
@Component
@SessionScope
public class CarritoSesion implements Serializable {

    private final Map<Integer, ItemCarrito> items = new LinkedHashMap<>();

    public Map<Integer, ItemCarrito> getItems() {
        return items;
    }
}
