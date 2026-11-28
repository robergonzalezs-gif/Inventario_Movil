package com.inventario.msinventario.repository;

import com.inventario.msinventario.model.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, String> {
}
