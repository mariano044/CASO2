package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.repository.CategoriaPostreRepository;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaPostreServiceImpl implements CategoriaPostreService {

    private final CategoriaPostreRepository categoriaPostreRepository;

    public CategoriaPostreServiceImpl(CategoriaPostreRepository categoriaPostreRepository) {
        this.categoriaPostreRepository = categoriaPostreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listarTodas() {
        return categoriaPostreRepository.findAll(Sort.by("nombre"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaPostre> listarActivas() {
        return categoriaPostreRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaPostre> buscarPorId(Integer idCategoria) {
        return categoriaPostreRepository.findById(idCategoria);
    }

    @Override
    @Transactional
    public CategoriaPostre guardar(CategoriaPostre categoria) {
        return categoriaPostreRepository.saveAndFlush(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Integer idCategoria) {
        categoriaPostreRepository.deleteById(idCategoria);
        categoriaPostreRepository.flush();
    }
}
