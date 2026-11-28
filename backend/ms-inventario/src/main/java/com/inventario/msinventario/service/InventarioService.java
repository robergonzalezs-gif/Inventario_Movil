package com.inventario.msinventario.service;

import com.inventario.msinventario.model.CategoriaEntity;
import com.inventario.msinventario.model.MovimientoEntity;
import com.inventario.msinventario.model.ProductoEntity;
import com.inventario.msinventario.repository.CategoriaRepository;
import com.inventario.msinventario.repository.MovimientoRepository;
import com.inventario.msinventario.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class InventarioService {

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;
    private final MovimientoRepository movimientoRepo;

    public InventarioService(
            ProductoRepository productoRepo,
            CategoriaRepository categoriaRepo,
            MovimientoRepository movimientoRepo
    ) {
        this.productoRepo = productoRepo;
        this.categoriaRepo = categoriaRepo;
        this.movimientoRepo = movimientoRepo;
    }

    public List<ProductoEntity> listarProductos() {
        return productoRepo.findAll();
    }

    public ProductoEntity obtenerPorSku(String sku) {
        return productoRepo.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + sku));
    }

    @Transactional
    public ProductoEntity crearProducto(ProductoEntity dto) {
        String skuNormalizado = dto.getSku().trim().toUpperCase();
        if (productoRepo.existsBySkuIgnoreCase(skuNormalizado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con SKU: " + skuNormalizado);
        }
        dto.setSku(skuNormalizado);
        resolverNombreCategoria(dto);
        return productoRepo.save(dto);
    }

    @Transactional
    public ProductoEntity actualizarProducto(String sku, ProductoEntity cambios) {
        ProductoEntity existente = obtenerPorSku(sku);
        existente.setNombre(cambios.getNombre().trim());
        existente.setDescripcion(cambios.getDescripcion() != null ? cambios.getDescripcion().trim() : "");
        existente.setCategoriaId(cambios.getCategoriaId());
        existente.setMarca(cambios.getMarca() != null ? cambios.getMarca().trim() : "");
        existente.setCantidadDisponible(cambios.getCantidadDisponible());
        existente.setStockMinimo(cambios.getStockMinimo());
        existente.setUbicacion(cambios.getUbicacion() != null ? cambios.getUbicacion().trim() : existente.getUbicacion());
        existente.setCodigoBarras(cambios.getCodigoBarras() != null ? cambios.getCodigoBarras().trim() : "");
        existente.setPrecioClp(cambios.getPrecioClp());
        resolverNombreCategoria(existente);
        return productoRepo.save(existente);
    }

    @Transactional
    public void eliminarProducto(String sku) {
        ProductoEntity existente = obtenerPorSku(sku);
        productoRepo.delete(existente);
    }

    public List<CategoriaEntity> listarCategorias() {
        return categoriaRepo.findAll();
    }

    @Transactional
    public CategoriaEntity crearCategoria(CategoriaEntity categoria) {
        if (categoriaRepo.existsById(categoria.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoría ya existe: " + categoria.getId());
        }
        return categoriaRepo.save(categoria);
    }

    public List<MovimientoEntity> listarMovimientos() {
        return movimientoRepo.findAllByOrderByCreadoEnDesc();
    }

    public List<MovimientoEntity> listarMovimientosPorSku(String sku) {
        return movimientoRepo.findBySkuIgnoreCaseOrderByCreadoEnDesc(sku);
    }

    @Transactional
    public MovimientoEntity registrarMovimiento(MovimientoEntity mov) {
        if (mov.getCantidad() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
        }
        ProductoEntity prod = obtenerPorSku(mov.getSku());
        String tipo = mov.getTipo().trim().toUpperCase();

        int nuevoStock;
        switch (tipo) {
            case "ENTRADA" -> nuevoStock = prod.getCantidadDisponible() + mov.getCantidad();
            case "SALIDA" -> {
                if (prod.getCantidadDisponible() < mov.getCantidad()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Stock insuficiente. Disponible: " + prod.getCantidadDisponible() + ", solicitado: " + mov.getCantidad()
                    );
                }
                nuevoStock = prod.getCantidadDisponible() - mov.getCantidad();
            }
            case "AJUSTE" -> nuevoStock = mov.getCantidad();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de movimiento inválido: " + tipo);
        }

        prod.setCantidadDisponible(nuevoStock);
        productoRepo.save(prod);

        if (mov.getId() == null || mov.getId().isBlank()) {
            mov.setId("MOV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        mov.setSku(prod.getSku());
        mov.setNombreProducto(prod.getNombre());
        mov.setTipo(tipo);
        if (mov.getFechaHoraFormateada() == null || mov.getFechaHoraFormateada().isBlank()) {
            mov.setFechaHoraFormateada(LocalDateTime.now().format(FECHA_FMT));
        }
        if (mov.getNotaReferencia() == null || mov.getNotaReferencia().isBlank()) {
            mov.setNotaReferencia("Sin observación especificada");
        }
        mov.setCreadoEn(LocalDateTime.now());
        return movimientoRepo.save(mov);
    }

    private void resolverNombreCategoria(ProductoEntity prod) {
        categoriaRepo.findById(prod.getCategoriaId()).ifPresent(cat -> prod.setNombreCategoria(cat.getNombre()));
    }
}
