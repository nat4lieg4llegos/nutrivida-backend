package cl.duoc.nutrivida_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiracion}")
    private long expiracion;

    private SecretKey getClave() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // El token guarda el usuario (subject) y su rol (claim "rol")
    public String generarToken(String usuario, String rol) {
        return Jwts.builder()
                .subject(usuario)
                .claim("rol", rol)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiracion))
                .signWith(getClave())
                .compact();
    }

    // Si el token es falso o está vencido, lanza una excepción
    private Claims leerToken(String token) {
        return Jwts.parser()
                .verifyWith(getClave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerUsuario(String token) {
        return leerToken(token).getSubject();
    }

    public String obtenerRol(String token) {
        return leerToken(token).get("rol", String.class);
    }
}
