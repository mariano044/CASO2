package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import java.util.List;
import java.util.Optional;

public interface CategoriaPostreService {

    List<CategoriaPostre> listarTodas();

    List<CategoriaPostre> listarActivas();

    Optional<CategoriaPostre> buscarPorId(Integer idCategoria);

    CategoriaPostre guardar(CategoriaPostre categoria);

    void eliminar(Integer idCategoria);
}
