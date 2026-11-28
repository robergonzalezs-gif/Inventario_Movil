package com.inventario.msinventario.repository;

import com.inventario.msinventario.model.ProductoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<ProductoEntity, String> {
    Optional<ProductoEntity> findBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCase(String sku);
    List<ProductoEntity> findByCategoriaId(String categoriaId);
}
