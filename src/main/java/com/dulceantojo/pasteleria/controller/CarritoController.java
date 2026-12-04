package com.dulceantojo.pasteleria.controller;

import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.service.CarritoService;
import com.dulceantojo.pasteleria.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private static final String REDIRIGIR_CARRITO = "redirect:/carrito";

    private final CarritoService carritoService;
    private final PedidoService pedidoService;

    public CarritoController(CarritoService carritoService, PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String verCarrito(Model model) {
        model.addAttribute("items", carritoService.listarItems());
        try {
            model.addAttribute("resumen", carritoService.obtenerResumen());
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "carrito/carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idPostre, @RequestParam(defaultValue = "1") int cantidad,
                          RedirectAttributes atributos) {
        try {
            carritoService.agregarPostre(idPostre, cantidad);
            atributos.addFlashAttribute("exito", "Postre agregado al carrito.");
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/postres/catalogo";
    }

    @PostMapping("/cambiar")
    public String cambiarCantidad(@RequestParam Integer idPostre, @RequestParam int cantidad,
                                  RedirectAttributes atributos) {
        try {
            carritoService.cambiarCantidad(idPostre, cantidad);
            atributos.addFlashAttribute("exito", "Cantidad modificada correctamente.");
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
        }
        return REDIRIGIR_CARRITO;
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPostre, RedirectAttributes atributos) {
        carritoService.quitarPostre(idPostre);
        atributos.addFlashAttribute("exito", "Postre eliminado del carrito.");
        return REDIRIGIR_CARRITO;
    }

    @PostMapping("/confirmar")
    public String confirmar(Principal principal, RedirectAttributes atributos) {
        try {
            Pedido pedido = pedidoService.confirmarPedido(principal.getName());
            atributos.addFlashAttribute("exito", "¡Pedido #" + pedido.getIdPedido() + " creado con éxito!");
            return "redirect:/pedidos/" + pedido.getIdPedido();
        } catch (ReglaNegocioException e) {
            atributos.addFlashAttribute("error", e.getMessage());
            return REDIRIGIR_CARRITO;
        }
    }
}
