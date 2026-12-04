package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PostreService {

    List<Postre> listarTodos();

    List<Postre> listarCatalogo();

    Optional<Postre> buscarPorId(Integer idPostre);

    Postre guardar(Postre postre);

    void eliminar(Integer idPostre);

    List<Postre> consultarActivosPorCategoria(Integer idCategoria);

    List<Postre> consultarPorRangoPrecio(BigDecimal minimo, BigDecimal maximo);
}
