package com.dulceantojo.pasteleria.service;

import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.repository.VentaPorPostre;
import java.util.List;

public interface PedidoService {

    Pedido confirmarPedido(String username);

    List<Pedido> listarPedidosDeUsuario(String username);

    Pedido buscarPedidoDePropietario(Integer idPedido, String username);

    List<VentaPorPostre> obtenerReporteVentas();
}
