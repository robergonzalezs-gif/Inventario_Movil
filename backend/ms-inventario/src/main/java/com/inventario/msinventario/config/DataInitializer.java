package com.inventario.msinventario.config;

import com.inventario.msinventario.model.CategoriaEntity;
import com.inventario.msinventario.model.MovimientoEntity;
import com.inventario.msinventario.model.ProductoEntity;
import com.inventario.msinventario.repository.CategoriaRepository;
import com.inventario.msinventario.repository.MovimientoRepository;
import com.inventario.msinventario.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;
    private final MovimientoRepository movimientoRepo;

    public DataInitializer(
            CategoriaRepository categoriaRepo,
            ProductoRepository productoRepo,
            MovimientoRepository movimientoRepo
    ) {
        this.categoriaRepo = categoriaRepo;
        this.productoRepo = productoRepo;
        this.movimientoRepo = movimientoRepo;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepo.count() == 0) {
            categoriaRepo.saveAll(List.of(
                    new CategoriaEntity("CAT-01", "Redes & Telecom", "Routers, Switches y Access Points"),
                    new CategoriaEntity("CAT-02", "Cómputo & Servidores", "Laptops, Desktops y Servidores"),
                    new CategoriaEntity("CAT-03", "Periféricos", "Monitores, Teclados y Mouses"),
                    new CategoriaEntity("CAT-04", "Almacenamiento TI", "SSD, HDD Enterprise y RAM"),
                    new CategoriaEntity("CAT-05", "Insumos & Cableado", "Cables UTP, Patch Panels y UPS")
            ));
        }

        if (productoRepo.count() == 0) {
            productoRepo.saveAll(List.of(
                    new ProductoEntity("SKU-TEL-101", "Router Gigabit Dual-Band AC1200", "Router empresarial para redes PYME", "CAT-01", "Redes & Telecom", "Cisco", 15, 5, "Bodega Redes - Pasillo A", "7891000101", 89990L),
                    new ProductoEntity("SKU-TEL-102", "Switch Gestionable 24p PoE+", "Switch L2+ Gigabit con PoE+", "CAT-01", "Redes & Telecom", "TP-Link", 3, 5, "Bodega Redes - Pasillo A", "7891000102", 249990L),
                    new ProductoEntity("SKU-TEL-103", "Access Point WiFi 6 AX1800", "Punto de acceso empresarial WiFi 6", "CAT-01", "Redes & Telecom", "Ubiquiti", 12, 4, "Bodega Redes - Pasillo B", "7891000103", 159990L),
                    new ProductoEntity("SKU-CMP-201", "Laptop ThinkPad E14 Gen 4", "Notebook 16GB RAM 512GB NVMe", "CAT-02", "Cómputo & Servidores", "Lenovo", 8, 3, "Bodega Cómputo - Estante 2", "7891000201", 899990L),
                    new ProductoEntity("SKU-CMP-202", "Mini PC Edge Core i5", "Computador compacto empresarial 16GB", "CAT-02", "Cómputo & Servidores", "Dell", 2, 4, "Bodega Cómputo - Estante 1", "7891000202", 549990L),
                    new ProductoEntity("SKU-PER-301", "Monitor Empresarial 27 FHD", "Monitor IPS 75Hz ergonómico", "CAT-03", "Periféricos", "LG", 12, 4, "Bodega Accesorios - Nivel 3", "7891000301", 189990L),
                    new ProductoEntity("SKU-PER-302", "Kit Teclado y Mouse Inalámbrico", "Combo oficina USB receptor unificado", "CAT-03", "Periféricos", "Logitech", 22, 10, "Bodega Accesorios - Nivel 1", "7891000302", 34990L),
                    new ProductoEntity("SKU-ALM-401", "SSD NVMe M.2 1TB PCIe 4.0", "Unidad de estado sólido alta velocidad", "CAT-04", "Almacenamiento TI", "Kingston", 4, 8, "Bodega Componentes - Caja B", "7891000401", 94990L),
                    new ProductoEntity("SKU-ALM-402", "Memoria RAM DDR4 16GB ECC", "Módulo RAM empresarial para servidor", "CAT-04", "Almacenamiento TI", "Crucial", 30, 10, "Bodega Componentes - Caja A", "7891000402", 69990L),
                    new ProductoEntity("SKU-INS-501", "Bobina Cable UTP Cat6 305m", "Cable de red 100% cobre exterior", "CAT-05", "Insumos & Cableado", "Furukawa", 6, 5, "Bodega Insumos - Rack C", "7891000501", 139990L),
                    new ProductoEntity("SKU-INS-502", "Conectores RJ45 Cat6 (100u)", "Caja de plugs modulares blindados", "CAT-05", "Insumos & Cableado", "AMP", 1, 5, "Bodega Insumos - Gabinete 4", "7891000502", 24990L)
            ));
        }

        if (movimientoRepo.count() == 0) {
            movimientoRepo.saveAll(List.of(
                    new MovimientoEntity("MOV-001", "SKU-TEL-101", "Router Gigabit Dual-Band AC1200", "ENTRADA", 20, "USR-001", "Carlos Bodega", "BODEGA", "05-10-2026 09:15", "Carga inicial de proveedor"),
                    new MovimientoEntity("MOV-002", "SKU-TEL-101", "Router Gigabit Dual-Band AC1200", "SALIDA", 5, "USR-001", "Carlos Bodega", "BODEGA", "06-10-2026 14:30", "Despacho a cliente corporativo"),
                    new MovimientoEntity("MOV-003", "SKU-TEL-102", "Switch Gestionable 24p PoE+", "SALIDA", 7, "USR-001", "Carlos Bodega", "BODEGA", "07-10-2026 11:00", "Despacho a sucursal"),
                    new MovimientoEntity("MOV-004", "SKU-ALM-401", "SSD NVMe M.2 1TB PCIe 4.0", "SALIDA", 6, "USR-001", "Carlos Bodega", "BODEGA", "08-10-2026 16:45", "Mantención laboratorio TI")
            ));
        }
    }
}
