package com.dulceantojo.pasteleria.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Traduce entre el enum Java (ACTIVO) y el ENUM de MySQL ('Activo'). */
@Converter
public class EstadoPedidoConverter implements AttributeConverter<EstadoPedido, String> {

    @Override
    public String convertToDatabaseColumn(EstadoPedido estado) {
        return estado == null ? null : estado.getEtiqueta();
    }

    @Override
    public EstadoPedido convertToEntityAttribute(String etiqueta) {
        return etiqueta == null ? null : EstadoPedido.desdeEtiqueta(etiqueta);
    }
}
