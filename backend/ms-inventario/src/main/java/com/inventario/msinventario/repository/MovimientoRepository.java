package com.inventario.msinventario.repository;

import com.inventario.msinventario.model.MovimientoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoRepository extends JpaRepository<MovimientoEntity, String> {
    List<MovimientoEntity> findBySkuIgnoreCaseOrderByCreadoEnDesc(String sku);
    List<MovimientoEntity> findAllByOrderByCreadoEnDesc();
}
