package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.repository.CategoriaPostreRepository;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.service.PostreService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostreServiceImpl implements PostreService {

    private final PostreRepository postreRepository;
    private final CategoriaPostreRepository categoriaPostreRepository;

    public PostreServiceImpl(PostreRepository postreRepository,
                             CategoriaPostreRepository categoriaPostreRepository) {
        this.postreRepository = postreRepository;
        this.categoriaPostreRepository = categoriaPostreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listarTodos() {
        return postreRepository.findAll(Sort.by("nombre"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> listarCatalogo() {
        return postreRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Postre> buscarPorId(Integer idPostre) {
        return postreRepository.findById(idPostre);
    }

    @Override
    @Transactional
    public Postre guardar(Postre postre) {
        Integer idCategoria = postre.getCategoria() == null ? null : postre.getCategoria().getIdCategoria();
        CategoriaPostre categoria = categoriaPostreRepository.findById(idCategoria == null ? -1 : idCategoria)
                .orElseThrow(() -> new ReglaNegocioException("La categoría seleccionada no existe."));
        postre.setCategoria(categoria);
        return postreRepository.saveAndFlush(postre);
    }

    @Override
    @Transactional
    public void eliminar(Integer idPostre) {
        postreRepository.deleteById(idPostre);
        postreRepository.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarActivosPorCategoria(Integer idCategoria) {
        return postreRepository.findByCategoria_IdCategoriaAndActivoTrueOrderByNombreAsc(idCategoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postre> consultarPorRangoPrecio(BigDecimal minimo, BigDecimal maximo) {
        return postreRepository.buscarDisponiblesPorRangoPrecio(minimo, maximo);
    }
}
