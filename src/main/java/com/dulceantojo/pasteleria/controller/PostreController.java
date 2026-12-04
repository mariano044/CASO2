package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import com.dulceantojo.pasteleria.service.PostreService;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/postres")
public class PostreController {

    private static final String VISTA_FORMULARIO = "postres/form";
    private static final String REDIRIGIR_LISTA = "redirect:/postres";

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;

    public PostreController(PostreService postreService, CategoriaPostreService categoriaPostreService) {
        this.postreService = postreService;
        this.categoriaPostreService = categoriaPostreService;
    }

    @ModelAttribute("categorias")
    public List<CategoriaPostre> cargarCategorias() {
        return categoriaPostreService.listarActivas();
    }

    @GetMapping("/catalogo")
    public String mostrarCatalogo(Model model) {
        model.addAttribute("postres", postreService.listarCatalogo());
        return "postres/catalogo";
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("postres", postreService.listarTodos());
        return "postres/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Postre postre = new Postre();
        postre.setCategoria(new CategoriaPostre());
        model.addAttribute("postre", postre);
        return VISTA_FORMULARIO;
    }

    @GetMapping("/editar/{idPostre}")
    public String mostrarFormularioEdicion(@PathVariable Integer idPostre, Model model,
                                           RedirectAttributes atributos) {
        return postreService.buscarPorId(idPostre)
                .map(postre -> {
                    model.addAttribute("postre", postre);
                    return VISTA_FORMULARIO;
                })
                .orElseGet(() -> {
                    atributos.addFlashAttribute("error", "El postre no existe.");
                    return REDIRIGIR_LISTA;
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("postre") Postre postre, BindingResult resultado,
                          RedirectAttributes atributos) {
        if (postre.getCategoria() == null) {
            postre.setCategoria(new CategoriaPostre());
        }
        if (postre.getCategoria().getIdCategoria() == null) {
            resultado.rejectValue("categoria.idCategoria", "requerida", "Seleccione una categoría.");
        }
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        boolean esNuevo = postre.getIdPostre() == null;
        try {
            postreService.guardar(postre);
        } catch (ReglaNegocioException e) {
            resultado.rejectValue("categoria.idCategoria", "invalida", e.getMessage());
            return VISTA_FORMULARIO;
        }
        atributos.addFlashAttribute("exito",
                esNuevo ? "Postre creado correctamente." : "Postre modificado correctamente.");
        return REDIRIGIR_LISTA;
    }

    @PostMapping("/eliminar/{idPostre}")
    public String eliminar(@PathVariable Integer idPostre, RedirectAttributes atributos) {
        try {
            postreService.eliminar(idPostre);
            atributos.addFlashAttribute("exito", "Postre eliminado correctamente.");
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error",
                    "No se puede eliminar: el postre ya forma parte de pedidos. Desactívelo en su lugar.");
        }
        return REDIRIGIR_LISTA;
    }
}
