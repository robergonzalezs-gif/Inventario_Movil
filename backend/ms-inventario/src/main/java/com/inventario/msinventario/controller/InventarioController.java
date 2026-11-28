package com.inventario.msinventario.controller;

import com.inventario.msinventario.model.CategoriaEntity;
import com.inventario.msinventario.model.MovimientoEntity;
import com.inventario.msinventario.model.ProductoEntity;
import com.inventario.msinventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "ms-inventario", "estado", "UP");
    }

    @GetMapping("/productos")
    public List<ProductoEntity> listarProductos() {
        return service.listarProductos();
    }

    @GetMapping("/productos/{sku}")
    public ProductoEntity obtenerProducto(@PathVariable String sku) {
        return service.obtenerPorSku(sku);
    }

    @PostMapping("/productos")
    public ResponseEntity<ProductoEntity> crearProducto(@Valid @RequestBody ProductoEntity producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearProducto(producto));
    }

    @PutMapping("/productos/{sku}")
    public ProductoEntity actualizarProducto(@PathVariable String sku, @Valid @RequestBody ProductoEntity producto) {
        return service.actualizarProducto(sku, producto);
    }

    @DeleteMapping("/productos/{sku}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable String sku) {
        service.eliminarProducto(sku);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categorias")
    public List<CategoriaEntity> listarCategorias() {
        return service.listarCategorias();
    }

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaEntity> crearCategoria(@Valid @RequestBody CategoriaEntity categoria) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCategoria(categoria));
    }

    @GetMapping("/movimientos")
    public List<MovimientoEntity> listarMovimientos() {
        return service.listarMovimientos();
    }

    @GetMapping("/movimientos/producto/{sku}")
    public List<MovimientoEntity> listarMovimientosPorProducto(@PathVariable String sku) {
        return service.listarMovimientosPorSku(sku);
    }

    @PostMapping("/movimientos")
    public ResponseEntity<MovimientoEntity> registrarMovimiento(@Valid @RequestBody MovimientoEntity movimiento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarMovimiento(movimiento));
    }
}
