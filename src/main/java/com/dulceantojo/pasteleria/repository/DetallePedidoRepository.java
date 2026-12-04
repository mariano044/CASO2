package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.DetallePedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    // Consulta 3 (SQL nativa): ventas por postre con JOIN y GROUP BY
    @Query(value = """
            SELECT p.nombre AS nombre,
                   CAST(SUM(d.cantidad) AS SIGNED) AS unidades,
                   SUM(d.cantidad * d.precio_historico) AS monto
            FROM detalle_pedido d
            JOIN postre p ON p.id_postre = d.id_postre
            JOIN pedido pe ON pe.id_pedido = d.id_pedido
            WHERE pe.estado <> 'Anulado'
            GROUP BY p.id_postre, p.nombre
            ORDER BY monto DESC
            """, nativeQuery = true)
    List<VentaPorPostre> reporteVentasPorPostre();
}
