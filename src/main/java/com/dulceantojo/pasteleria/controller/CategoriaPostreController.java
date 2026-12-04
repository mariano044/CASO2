package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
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
@RequestMapping("/categorias")
public class CategoriaPostreController {

    private static final String VISTA_FORMULARIO = "categorias/form";
    private static final String REDIRIGIR_LISTA = "redirect:/categorias";

    private final CategoriaPostreService categoriaPostreService;

    public CategoriaPostreController(CategoriaPostreService categoriaPostreService) {
        this.categoriaPostreService = categoriaPostreService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaPostreService.listarTodas());
        return "categorias/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNueva(Model model) {
        model.addAttribute("categoria", new CategoriaPostre());
        return VISTA_FORMULARIO;
    }

    @GetMapping("/editar/{idCategoria}")
    public String mostrarFormularioEdicion(@PathVariable Integer idCategoria, Model model,
                                           RedirectAttributes atributos) {
        return categoriaPostreService.buscarPorId(idCategoria)
                .map(categoria -> {
                    model.addAttribute("categoria", categoria);
                    return VISTA_FORMULARIO;
                })
                .orElseGet(() -> {
                    atributos.addFlashAttribute("error", "La categoría no existe.");
                    return REDIRIGIR_LISTA;
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("categoria") CategoriaPostre categoria,
                          BindingResult resultado, RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        boolean esNueva = categoria.getIdCategoria() == null;
        try {
            categoriaPostreService.guardar(categoria);
        } catch (DataIntegrityViolationException e) {
            resultado.rejectValue("nombre", "duplicado", "Ya existe una categoría con ese nombre.");
            return VISTA_FORMULARIO;
        }
        atributos.addFlashAttribute("exito",
                esNueva ? "Categoría creada correctamente." : "Categoría modificada correctamente.");
        return REDIRIGIR_LISTA;
    }

    @PostMapping("/eliminar/{idCategoria}")
    public String eliminar(@PathVariable Integer idCategoria, RedirectAttributes atributos) {
        try {
            categoriaPostreService.eliminar(idCategoria);
            atributos.addFlashAttribute("exito", "Categoría eliminada correctamente.");
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error",
                    "No se puede eliminar: la categoría tiene postres asociados.");
        }
        return REDIRIGIR_LISTA;
    }
}
