package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/mis-pedidos")
    public String listarMisPedidos(Principal principal, Model model) {
        model.addAttribute("pedidos", pedidoService.listarPedidosDeUsuario(principal.getName()));
        return "pedidos/mis-pedidos";
    }

    @GetMapping("/{idPedido}")
    public String verDetalle(@PathVariable Integer idPedido, Principal principal, Model model,
                             RedirectAttributes atributos) {
        try {
            model.addAttribute("pedido", pedidoService.buscarPedidoDePropietario(idPedido, principal.getName()));
            return "pedidos/detalle";
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/mis-pedidos";
        }
    }
}
