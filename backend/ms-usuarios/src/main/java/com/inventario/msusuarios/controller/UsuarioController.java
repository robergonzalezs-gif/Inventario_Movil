package com.inventario.msusuarios.controller;

import com.inventario.msusuarios.model.UsuarioEntity;
import com.inventario.msusuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository usuarioRepo;

    public UsuarioController(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public record LoginRequest(String usuarioOCorreo, String clave) {}

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "ms-usuarios", "estado", "UP");
    }

    @PostMapping("/auth/login")
    public UsuarioEntity login(@RequestBody LoginRequest req) {
        if (req.usuarioOCorreo() == null || req.usuarioOCorreo().isBlank() || req.clave() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe ingresar usuario/correo y contraseña");
        }
        String input = req.usuarioOCorreo().trim();
        UsuarioEntity usuario = usuarioRepo.findByUsuarioIgnoreCaseOrCorreoIgnoreCase(input, input)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario o correo ingresado no existe."));

        if (!usuario.getClave().equals(req.clave())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Contraseña incorrecta. Intente nuevamente.");
        }
        return usuario;
    }

    @GetMapping("/usuarios")
    public List<UsuarioEntity> listarUsuarios() {
        return usuarioRepo.findAll();
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioEntity obtenerUsuario(@PathVariable String id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioEntity> crearUsuario(@Valid @RequestBody UsuarioEntity nuevo) {
        if (usuarioRepo.existsByUsuarioIgnoreCase(nuevo.getUsuario().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el usuario: " + nuevo.getUsuario());
        }
        if (usuarioRepo.existsByCorreoIgnoreCase(nuevo.getCorreo().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el correo: " + nuevo.getCorreo());
        }
        if (nuevo.getId() == null || nuevo.getId().isBlank()) {
            nuevo.setId("USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        nuevo.setUsuario(nuevo.getUsuario().trim());
        nuevo.setCorreo(nuevo.getCorreo().trim());
        nuevo.setRol(nuevo.getRol().trim().toUpperCase());
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepo.save(nuevo));
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioEntity actualizarUsuario(@PathVariable String id, @Valid @RequestBody UsuarioEntity cambios) {
        UsuarioEntity existente = obtenerUsuario(id);
        existente.setNombre(cambios.getNombre().trim());
        existente.setCorreo(cambios.getCorreo().trim());
        existente.setClave(cambios.getClave());
        existente.setRol(cambios.getRol().trim().toUpperCase());
        return usuarioRepo.save(existente);
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable String id) {
        UsuarioEntity existente = obtenerUsuario(id);
        usuarioRepo.delete(existente);
        return ResponseEntity.noContent().build();
    }
}
