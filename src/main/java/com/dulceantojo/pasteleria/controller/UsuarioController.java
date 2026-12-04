package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Rol;
import com.dulceantojo.pasteleria.dto.UsuarioEdicionForm;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final String VISTA_FORMULARIO = "usuarios/form";
    private static final String REDIRIGIR_LISTA = "redirect:/usuarios";

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("roles")
    public List<Rol> cargarRoles() {
        return usuarioService.listarRoles();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuarios/lista";
    }

    @GetMapping("/editar/{idUsuario}")
    public String mostrarFormularioEdicion(@PathVariable Integer idUsuario, Model model,
                                           RedirectAttributes atributos) {
        return usuarioService.buscarPorId(idUsuario)
                .map(usuario -> {
                    model.addAttribute("usuarioForm", usuarioService.construirFormularioEdicion(usuario));
                    return VISTA_FORMULARIO;
                })
                .orElseGet(() -> {
                    atributos.addFlashAttribute("error", "El usuario no existe.");
                    return REDIRIGIR_LISTA;
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioEdicionForm usuarioForm,
                          BindingResult resultado, Model model, RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        try {
            usuarioService.actualizar(usuarioForm);
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return VISTA_FORMULARIO;
        }
        atributos.addFlashAttribute("exito", "Usuario modificado correctamente.");
        return REDIRIGIR_LISTA;
    }

    @PostMapping("/estado/{idUsuario}")
    public String cambiarEstado(@PathVariable Integer idUsuario, Principal principal,
                                RedirectAttributes atributos) {
        try {
            usuarioService.cambiarEstado(idUsuario, principal.getName());
            atributos.addFlashAttribute("exito", "Estado del usuario actualizado.");
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
        }
        return REDIRIGIR_LISTA;
    }

    @PostMapping("/eliminar/{idUsuario}")
    public String eliminar(@PathVariable Integer idUsuario, Principal principal,
                           RedirectAttributes atributos) {
        try {
            usuarioService.eliminar(idUsuario, principal.getName());
            atributos.addFlashAttribute("exito", "Usuario eliminado correctamente.");
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            atributos.addFlashAttribute("error",
                    "No se puede eliminar: el usuario tiene pedidos. Desactívelo en su lugar.");
        }
        return REDIRIGIR_LISTA;
    }
}
