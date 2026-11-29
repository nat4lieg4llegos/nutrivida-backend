package cl.duoc.nutrivida_backend;

import cl.duoc.nutrivida_backend.model.Usuario;
import net.datafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsuarioTest {

    @Test
    void registrarUsuarioCliente() {
        // ARRANGE (preparar)
        Faker faker = new Faker();
        Usuario usuario = new Usuario();

        // ACT (ejecutar)
        usuario.setUsername(faker.internet().emailAddress());
        usuario.setPassword(faker.internet().password(8, 15));
        usuario.setRol("USER");
        System.out.println(usuario);

        // ASSERT (verificar)
        assertNotNull(usuario.getUsername());
        assertEquals("USER", usuario.getRol());
    }

    @Test
    void cifrarContrasenaConBCrypt() {
        // ARRANGE (preparar)
        Faker faker = new Faker();
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String contrasena = faker.internet().password(8, 15);

        // ACT (ejecutar)
        String cifrada = encoder.encode(contrasena);
        System.out.println(contrasena + " -> " + cifrada);

        // ASSERT (verificar)
        assertNotEquals(contrasena, cifrada);            // no se guarda en texto plano
        assertTrue(encoder.matches(contrasena, cifrada)); // la contraseña correcta coincide
    }
}
