package com.inventario.msinventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos")
public class MovimientoEntity {

    @Id
    @Column(length = 40, nullable = false)
    private String id;

    @Column(length = 40, nullable = false)
    @NotBlank(message = "El SKU del producto es obligatorio")
    private String sku;

    @Column(name = "nombre_producto", length = 150, nullable = false)
    private String nombreProducto = "";

    @Column(length = 20, nullable = false)
    @NotBlank(message = "El tipo de movimiento es obligatorio (ENTRADA, SALIDA, AJUSTE)")
    private String tipo;

    @Column(nullable = false)
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private int cantidad;

    @Column(name = "usuario_id", length = 30, nullable = false)
    private String usuarioId = "";

    @Column(name = "nombre_usuario", length = 120, nullable = false)
    private String nombreUsuario = "";

    @Column(name = "rol_usuario", length = 30, nullable = false)
    private String rolUsuario = "BODEGA";

    @Column(name = "fecha_hora_formateada", length = 30, nullable = false)
    private String fechaHoraFormateada = "";

    @Column(name = "nota_referencia", length = 255, nullable = false)
    private String notaReferencia = "";

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public MovimientoEntity() {
    }

    public MovimientoEntity(
            String id,
            String sku,
            String nombreProducto,
            String tipo,
            int cantidad,
            String usuarioId,
            String nombreUsuario,
            String rolUsuario,
            String fechaHoraFormateada,
            String notaReferencia
    ) {
        this.id = id;
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
        this.rolUsuario = rolUsuario;
        this.fechaHoraFormateada = fechaHoraFormateada;
        this.notaReferencia = notaReferencia;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getRolUsuario() { return rolUsuario; }
    public void setRolUsuario(String rolUsuario) { this.rolUsuario = rolUsuario; }

    public String getFechaHoraFormateada() { return fechaHoraFormateada; }
    public void setFechaHoraFormateada(String fechaHoraFormateada) { this.fechaHoraFormateada = fechaHoraFormateada; }

    public String getNotaReferencia() { return notaReferencia; }
    public void setNotaReferencia(String notaReferencia) { this.notaReferencia = notaReferencia; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
