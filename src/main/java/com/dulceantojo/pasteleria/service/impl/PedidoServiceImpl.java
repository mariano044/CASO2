package com.dulceantojo.pasteleria.service.impl;

import com.dulceantojo.pasteleria.domain.DetallePedido;
import com.dulceantojo.pasteleria.domain.EstadoPedido;
import com.dulceantojo.pasteleria.domain.Pedido;
import com.dulceantojo.pasteleria.domain.Postre;
import com.dulceantojo.pasteleria.domain.Usuario;
import com.dulceantojo.pasteleria.dto.ItemCarrito;
import com.dulceantojo.pasteleria.dto.ResumenCarrito;
import com.dulceantojo.pasteleria.exception.ReglaNegocioException;
import com.dulceantojo.pasteleria.repository.DetallePedidoRepository;
import com.dulceantojo.pasteleria.repository.PedidoRepository;
import com.dulceantojo.pasteleria.repository.PostreRepository;
import com.dulceantojo.pasteleria.repository.UsuarioRepository;
import com.dulceantojo.pasteleria.repository.VentaPorPostre;
import com.dulceantojo.pasteleria.service.CarritoService;
import com.dulceantojo.pasteleria.service.PedidoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final PostreRepository postreRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoService carritoService;

    public PedidoServiceImpl(PedidoRepository pedidoRepository,
                             DetallePedidoRepository detallePedidoRepository,
                             PostreRepository postreRepository,
                             UsuarioRepository usuarioRepository,
                             CarritoService carritoService) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.postreRepository = postreRepository;
        this.usuarioRepository = usuarioRepository;
        this.carritoService = carritoService;
    }

    @Override
    @Transactional
    public Pedido confirmarPedido(String username) {
        List<ItemCarrito> items = carritoService.listarItems();
        if (items.isEmpty()) {
            throw new ReglaNegocioException("El carrito está vacío.");
        }
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.ACTIVO);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            Postre postre = postreRepository.buscarParaActualizar(item.getIdPostre())
                    .orElseThrow(() -> new ReglaNegocioException("Un postre del carrito ya no existe."));
            if (!postre.isActivo()) {
                throw new ReglaNegocioException("El postre «" + postre.getNombre() + "» ya no está disponible.");
            }
            if (postre.getExistencias() < item.getCantidad()) {
                throw new ReglaNegocioException("Solo quedan " + postre.getExistencias()
                        + " unidades de «" + postre.getNombre() + "».");
            }
            postre.setExistencias(postre.getExistencias() - item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPostre(postre);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioHistorico(postre.getPrecio());
            pedido.agregarDetalle(detalle);
            subtotal = subtotal.add(detalle.getSubtotal());
        }

        ResumenCarrito resumen = carritoService.construirResumen(subtotal);
        pedido.setSubtotal(resumen.getSubtotal());
        pedido.setImpuesto(resumen.getImpuesto());
        pedido.setEnvio(resumen.getEnvio());
        pedido.setTotal(resumen.getTotal());

        Pedido guardado = pedidoRepository.save(pedido);
        carritoService.vaciar();
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosDeUsuario(String username) {
        return pedidoRepository.findByUsuario_UsernameOrderByFechaDesc(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido buscarPedidoDePropietario(Integer idPedido, String username) {
        Pedido pedido = pedidoRepository.findByIdPedidoAndUsuario_Username(idPedido, username)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró el pedido solicitado."));
        pedido.getDetalles().size();
        return pedido;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaPorPostre> obtenerReporteVentas() {
        return detallePedidoRepository.reporteVentasPorPostre();
    }
}
