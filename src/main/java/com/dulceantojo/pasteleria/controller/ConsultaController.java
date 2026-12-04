package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.service.CategoriaPostreService;
import com.dulceantojo.pasteleria.service.PedidoService;
import com.dulceantojo.pasteleria.service.PostreService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;
    private final PedidoService pedidoService;

    public ConsultaController(PostreService postreService,
                              CategoriaPostreService categoriaPostreService,
                              PedidoService pedidoService) {
        this.postreService = postreService;
        this.categoriaPostreService = categoriaPostreService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/postres")
    public String consultarPostres(@RequestParam(required = false) Integer idCategoria,
                                   @RequestParam(required = false) BigDecimal minimo,
                                   @RequestParam(required = false) BigDecimal maximo,
                                   Model model) {
        model.addAttribute("categorias", categoriaPostreService.listarActivas());
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("minimo", minimo);
        model.addAttribute("maximo", maximo);

        if (idCategoria != null) {
            model.addAttribute("resultadoCategoria", postreService.consultarActivosPorCategoria(idCategoria));
        }
        if (minimo != null && maximo != null) {
            if (minimo.compareTo(maximo) > 0) {
                model.addAttribute("error", "El precio mínimo no puede ser mayor que el máximo.");
            } else {
                model.addAttribute("resultadoPrecio", postreService.consultarPorRangoPrecio(minimo, maximo));
            }
        }
        return "consultas/postres";
    }

    @GetMapping("/reporte")
    public String mostrarReporteVentas(Model model) {
        model.addAttribute("ventas", pedidoService.obtenerReporteVentas());
        return "consultas/reporte";
    }
}
