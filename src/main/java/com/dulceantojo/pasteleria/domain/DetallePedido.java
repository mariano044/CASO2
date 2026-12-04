package com.dulceantojo.pasteleria.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_pedido")
public class DetallePedido implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Integer idDetalle;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_postre", nullable = false)
    private Postre postre;

    @Column(name = "precio_historico", nullable = false)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    public BigDecimal getSubtotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }

    public Integer getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Integer idDetalle) { this.idDetalle = idDetalle; }
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    public Postre getPostre() { return postre; }
    public void setPostre(Postre postre) { this.postre = postre; }
    public BigDecimal getPrecioHistorico() { return precioHistorico; }
    public void setPrecioHistorico(BigDecimal precioHistorico) { this.precioHistorico = precioHistorico; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
