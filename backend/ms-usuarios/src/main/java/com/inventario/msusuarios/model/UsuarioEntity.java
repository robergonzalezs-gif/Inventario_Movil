package com.inventario.msusuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "usuarios")
public class UsuarioEntity {

    @Id
    @Column(length = 30, nullable = false)
    private String id;

    @Column(length = 60, nullable = false, unique = true)
    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String usuario;

    @Column(length = 120, nullable = false)
    @NotBlank(message = "El nombre completo es obligatorio")
    private String nombre;

    @Column(length = 120, nullable = false, unique = true)
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    private String correo;

    @Column(length = 120, nullable = false)
    @NotBlank(message = "La contraseña es obligatoria")
    private String clave;

    @Column(length = 30, nullable = false)
    @NotBlank(message = "El rol es obligatorio")
    private String rol;

    public UsuarioEntity() {
    }

    public UsuarioEntity(String id, String usuario, String nombre, String correo, String clave, String rol) {
        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.correo = correo;
        this.clave = clave;
        this.rol = rol;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
