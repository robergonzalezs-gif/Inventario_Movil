package com.inventario.msusuarios.repository;

import com.inventario.msusuarios.model.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, String> {
    Optional<UsuarioEntity> findByUsuarioIgnoreCaseOrCorreoIgnoreCase(String usuario, String correo);
    boolean existsByUsuarioIgnoreCase(String usuario);
    boolean existsByCorreoIgnoreCase(String correo);
}
