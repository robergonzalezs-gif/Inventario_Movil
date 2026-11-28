package com.inventario.msinventario;

import com.inventario.msinventario.model.MovimientoEntity;
import com.inventario.msinventario.model.ProductoEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MsInventarioApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void crudCompletoYMovimientoActualizanStockEnBd() {
        // 1. Listar productos semilla
        ResponseEntity<ProductoEntity[]> lista = restTemplate.getForEntity("/api/v1/productos", ProductoEntity[].class);
        assertThat(lista.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(lista.getBody()).isNotEmpty();

        // 2. Crear producto
        ProductoEntity nuevo = new ProductoEntity(
                "SKU-INT-900", "Webcam 4K Pro", "Cámara conferencias",
                "CAT-03", "Periféricos", "Logitech", 10, 3, "Bodega Central", "999888777", 129990L
        );
        ResponseEntity<ProductoEntity> creado = restTemplate.postForEntity("/api/v1/productos", nuevo, ProductoEntity.class);
        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creado.getBody().getSku()).isEqualTo("SKU-INT-900");

        // 3. Actualizar producto (PUT)
        nuevo.setNombre("Webcam 4K Ultra");
        nuevo.setPrecioClp(139990L);
        ResponseEntity<ProductoEntity> actualizado = restTemplate.exchange(
                "/api/v1/productos/SKU-INT-900", HttpMethod.PUT, new HttpEntity<>(nuevo), ProductoEntity.class
        );
        assertThat(actualizado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(actualizado.getBody().getNombre()).isEqualTo("Webcam 4K Ultra");

        // 4. Registrar movimiento SALIDA de 4 unidades -> stock pasa de 10 a 6
        MovimientoEntity salida = new MovimientoEntity(
                null, "SKU-INT-900", "", "SALIDA", 4, "USR-001", "Carlos Bodega", "BODEGA", "", "Despacho test"
        );
        ResponseEntity<MovimientoEntity> movResp = restTemplate.postForEntity("/api/v1/movimientos", salida, MovimientoEntity.class);
        assertThat(movResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ProductoEntity despuesMov = restTemplate.getForObject("/api/v1/productos/SKU-INT-900", ProductoEntity.class);
        assertThat(despuesMov.getCantidadDisponible()).isEqualTo(6);

        // 5. Eliminar producto
        ResponseEntity<Void> borrado = restTemplate.exchange(
                "/api/v1/productos/SKU-INT-900", HttpMethod.DELETE, null, Void.class
        );
        assertThat(borrado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
