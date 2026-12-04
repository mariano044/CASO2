package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private static final int CANTIDAD_DESTACADOS = 3;

    private final PostreService postreService;

    public InicioController(PostreService postreService) {
        this.postreService = postreService;
    }

    @GetMapping("/")
    public String mostrarInicio(Model model) {
        model.addAttribute("destacados",
                postreService.listarCatalogo().stream().limit(CANTIDAD_DESTACADOS).toList());
        return "index";
    }
}
