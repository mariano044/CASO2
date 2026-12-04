package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Parametro;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ParametroService {

    String CLAVE_IVA = "IVA_PORCENTAJE";
    String CLAVE_ENVIO = "COSTO_ENVIO";

    List<Parametro> listarTodos();

    Optional<Parametro> buscarPorId(Integer idParametro);

    Parametro guardar(Parametro parametro);

    void eliminar(Integer idParametro);

    BigDecimal obtenerValorNumerico(String clave);
}
