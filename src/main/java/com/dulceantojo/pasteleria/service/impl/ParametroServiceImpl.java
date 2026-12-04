package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.Parametro;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.repository.ParametroRepository;
import com.dulceantojo.pasteleria.service.ParametroService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParametroServiceImpl implements ParametroService {

    private final ParametroRepository parametroRepository;

    public ParametroServiceImpl(ParametroRepository parametroRepository) {
        this.parametroRepository = parametroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Parametro> listarTodos() {
        return parametroRepository.findAll(Sort.by("clave"));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Parametro> buscarPorId(Integer idParametro) {
        return parametroRepository.findById(idParametro);
    }

    @Override
    @Transactional
    public Parametro guardar(Parametro parametro) {
        return parametroRepository.saveAndFlush(parametro);
    }

    @Override
    @Transactional
    public void eliminar(Integer idParametro) {
        parametroRepository.deleteById(idParametro);
        parametroRepository.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal obtenerValorNumerico(String clave) {
        Parametro parametro = parametroRepository.findByClave(clave)
                .orElseThrow(() -> new ReglaNegocioException("Falta el parámetro de negocio: " + clave));
        try {
            return new BigDecimal(parametro.getValor().trim());
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("El parámetro " + clave + " no tiene un valor numérico válido.");
        }
    }
}
