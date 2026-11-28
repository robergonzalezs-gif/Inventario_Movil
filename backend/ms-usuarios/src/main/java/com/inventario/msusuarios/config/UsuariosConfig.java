package com.inventario.msusuarios.config;

import com.inventario.msusuarios.model.UsuarioEntity;
import com.inventario.msusuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RestControllerAdvice
public class UsuariosConfig implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;

    public UsuariosConfig(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() == 0) {
            usuarioRepo.saveAll(List.of(
                    new UsuarioEntity("USR-001", "cbodega", "Carlos Bodega", "carlos.bodega@digitaltotal.cl", "bodega123", "BODEGA"),
                    new UsuarioEntity("USR-002", "aventas", "Ana Ventas", "ana.ventas@digitaltotal.cl", "ventas123", "VENTAS"),
                    new UsuarioEntity("USR-003", "msupervisor", "Mariano Supervisor", "mariano.sup@digitaltotal.cl", "super123", "SUPERVISOR"),
                    new UsuarioEntity("USR-004", "eadmin", "Elena Admin", "elena.admin@digitaltotal.cl", "admin123", "ADMIN")
            ));
        }
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException ex) {
        String msg = ex.getReason() != null ? ex.getReason() : "Error de autenticación/usuarios";
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("error", msg));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
