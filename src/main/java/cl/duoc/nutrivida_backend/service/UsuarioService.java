package cl.duoc.nutrivida_backend.service;

import cl.duoc.nutrivida_backend.model.Usuario;
import cl.duoc.nutrivida_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Retorna el usuario solo si existe y la contraseña coincide con la cifrada en la base de datos
    public Optional<Usuario> validarCredenciales(String username, String password) {
        Optional<Usuario> usuario = usuarioRepository.findByUsername(username);
        if (usuario.isPresent() && passwordEncoder.matches(password, usuario.get().getPassword()))
            return usuario;
        else
            return Optional.empty();
    }

    // Registra un paciente nuevo con rol USER y la contraseña cifrada
    public Usuario registrarCliente(String username, String password) {
        if (usuarioRepository.findByUsername(username).isPresent())
            throw new RuntimeException("El usuario ya existe");
        else {
            Usuario usuario = new Usuario(null, username, passwordEncoder.encode(password), "USER");
            return usuarioRepository.save(usuario);
        }
    }
}
