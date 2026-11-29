package cl.duoc.nutrivida_backend.repository;

import cl.duoc.nutrivida_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Spring Data arma la consulta a partir del nombre del método: SELECT * FROM usuarios WHERE username = ?
    Optional<Usuario> findByUsername(String username);
}
