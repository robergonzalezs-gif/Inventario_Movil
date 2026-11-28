package com.inventario.msinventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "productos")
public class ProductoEntity {

    @Id
    @Column(length = 40, nullable = false)
    @NotBlank(message = "El SKU es obligatorio")
    private String sku;

    @Column(length = 150, nullable = false)
    @NotBlank(message = "El nombre del producto es obligatorio")
    private String nombre;

    @Column(length = 500, nullable = false)
    private String descripcion = "";

    @Column(name = "categoria_id", length = 20, nullable = false)
    @NotBlank(message = "La categoría es obligatoria")
    private String categoriaId;

    @Column(name = "nombre_categoria", length = 100, nullable = false)
    private String nombreCategoria = "General";

    @Column(length = 80, nullable = false)
    private String marca = "";

    @Column(name = "cantidad_disponible", nullable = false)
    @Min(value = 0, message = "La cantidad disponible no puede ser negativa")
    private int cantidadDisponible;

    @Column(name = "stock_minimo", nullable = false)
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private int stockMinimo;

    @Column(length = 150, nullable = false)
    private String ubicacion = "Bodega Principal";

    @Column(name = "codigo_barras", length = 80, nullable = false)
    private String codigoBarras = "";

    @Column(name = "precio_clp", nullable = false)
    @Min(value = 0, message = "El precio CLP no puede ser negativo")
    private long precioClp = 0L;

    public ProductoEntity() {
    }

    public ProductoEntity(
            String sku,
            String nombre,
            String descripcion,
            String categoriaId,
            String nombreCategoria,
            String marca,
            int cantidadDisponible,
            int stockMinimo,
            String ubicacion,
            String codigoBarras,
            long precioClp
    ) {
        this.sku = sku;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
        this.nombreCategoria = nombreCategoria;
        this.marca = marca;
        this.cantidadDisponible = cantidadDisponible;
        this.stockMinimo = stockMinimo;
        this.ubicacion = ubicacion;
        this.codigoBarras = codigoBarras;
        this.precioClp = precioClp;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoriaId() { return categoriaId; }
    public void setCategoriaId(String categoriaId) { this.categoriaId = categoriaId; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public int getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(int cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public long getPrecioClp() { return precioClp; }
    public void setPrecioClp(long precioClp) { this.precioClp = precioClp; }
}
