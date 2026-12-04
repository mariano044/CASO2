package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.dto.RegistroForm;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private static final String VISTA_FORMULARIO = "registro/form";
    private static final String REDIRIGIR_LOGIN = "redirect:/login";

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String mostrarFormulario(Model model) {
        model.addAttribute("registro", new RegistroForm());
        return VISTA_FORMULARIO;
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("registro") RegistroForm registro,
                            BindingResult resultado, Model model, RedirectAttributes atributos) {
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        try {
            usuarioService.registrar(registro);
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return VISTA_FORMULARIO;
        }
        atributos.addFlashAttribute("exito",
                "Registro exitoso. Revise su correo y abra el enlace para activar su cuenta.");
        return REDIRIGIR_LOGIN;
    }

    @GetMapping("/activar")
    public String activarCuenta(@RequestParam String token, RedirectAttributes atributos) {
        try {
            usuarioService.activarCuenta(token);
            atributos.addFlashAttribute("exito", "Cuenta activada. Ya puede iniciar sesión.");
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
        }
        return REDIRIGIR_LOGIN;
    }
}
