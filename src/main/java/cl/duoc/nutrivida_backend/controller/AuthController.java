package cl.duoc.nutrivida_backend.controller;

import cl.duoc.nutrivida_backend.model.LoginRequest;
import cl.duoc.nutrivida_backend.model.Usuario;
import cl.duoc.nutrivida_backend.security.JwtUtil;
import cl.duoc.nutrivida_backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Tag(name = "Autenticación", description = "Inicio de sesión y registro de usuarios con token JWT")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Inicia sesión", description = "Valida usuario y contraseña contra la tabla usuarios y retorna un token JWT con el rol (ADMIN o USER)")
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest login) {
        Optional<Usuario> usuario = usuarioService.validarCredenciales(login.getUsuario(), login.getPassword());
        if (usuario.isEmpty())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // 401

        String token = jwtUtil.generarToken(usuario.get().getUsername(), usuario.get().getRol());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "usuario", usuario.get().getUsername(),
                "rol", usuario.get().getRol())); // 200
    }

    @Operation(summary = "Registra un paciente", description = "Crea un usuario nuevo con rol USER y la contraseña cifrada con BCrypt")
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(@RequestBody LoginRequest datos) {
        if (datos.getUsuario() == null || datos.getUsuario().isBlank()
                || datos.getPassword() == null || datos.getPassword().isBlank())
            return ResponseEntity.badRequest().build(); // 400: faltan datos

        try {
            Usuario nuevo = usuarioService.registrarCliente(datos.getUsuario(), datos.getPassword());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("usuario", nuevo.getUsername(), "rol", nuevo.getRol())); // 201
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409: el usuario ya existe
        }
    }
}
