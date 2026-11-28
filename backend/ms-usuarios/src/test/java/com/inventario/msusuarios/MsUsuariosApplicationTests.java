package com.inventario.msusuarios;

import com.inventario.msusuarios.controller.UsuarioController.LoginRequest;
import com.inventario.msusuarios.model.UsuarioEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MsUsuariosApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void loginExitosoYFallidoYListarUsuarios() {
        ResponseEntity<UsuarioEntity[]> lista = restTemplate.getForEntity("/api/v1/usuarios", UsuarioEntity[].class);
        assertThat(lista.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(lista.getBody()).hasSizeGreaterThanOrEqualTo(4);

        ResponseEntity<UsuarioEntity> loginOk = restTemplate.postForEntity(
                "/api/v1/auth/login", new LoginRequest("eadmin", "admin123"), UsuarioEntity.class
        );
        assertThat(loginOk.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginOk.getBody().getRol()).isEqualTo("ADMIN");

        ResponseEntity<String> loginFail = restTemplate.postForEntity(
                "/api/v1/auth/login", new LoginRequest("eadmin", "clave_mala"), String.class
        );
        assertThat(loginFail.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
