package com.inventario.msinventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "categorias")
public class CategoriaEntity {

    @Id
    @Column(length = 20, nullable = false)
    @NotBlank(message = "El ID de categoría es obligatorio")
    private String id;

    @Column(length = 100, nullable = false)
    @NotBlank(message = "El nombre de categoría es obligatorio")
    private String nombre;

    @Column(length = 255, nullable = false)
    private String descripcion = "";

    public CategoriaEntity() {
    }

    public CategoriaEntity(String id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
