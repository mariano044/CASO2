package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Parametro;
import com.dulceantojo.pasteleria.service.ParametroService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parametros")
public class ParametroController {

    private static final String VISTA_FORMULARIO = "parametros/form";
    private static final String REDIRIGIR_LISTA = "redirect:/parametros";

    private final ParametroService parametroService;

    public ParametroController(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("parametros", parametroService.listarTodos());
        return "parametros/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("parametro", new Parametro());
        return VISTA_FORMULARIO;
    }

    @GetMapping("/editar/{idParametro}")
    public String mostrarFormularioEdicion(@PathVariable Integer idParametro, Model model,
                                           RedirectAttributes atributos) {
        return parametroService.buscarPorId(idParametro)
                .map(parametro -> {
                    model.addAttribute("parametro", parametro);
                    return VISTA_FORMULARIO;
                })
                .orElseGet(() -> {
                    atributos.addFlashAttribute("error", "El parámetro no existe.");
                    return REDIRIGIR_LISTA;
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("parametro") Parametro parametro,
                          BindingResult resultado, RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        boolean esNuevo = parametro.getIdParametro() == null;
        try {
            parametroService.guardar(parametro);
        } catch (DataIntegrityViolationException e) {
            resultado.rejectValue("clave", "duplicada", "Ya existe un parámetro con esa clave.");
            return VISTA_FORMULARIO;
        }
        atributos.addFlashAttribute("exito",
                esNuevo ? "Parámetro creado correctamente." : "Parámetro modificado correctamente.");
        return REDIRIGIR_LISTA;
    }

    @PostMapping("/eliminar/{idParametro}")
    public String eliminar(@PathVariable Integer idParametro, RedirectAttributes atributos) {
        parametroService.eliminar(idParametro);
        atributos.addFlashAttribute("exito", "Parámetro eliminado correctamente.");
        return REDIRIGIR_LISTA;
    }
}
