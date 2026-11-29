package cl.duoc.nutrivida_backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Usuarios que pueden iniciar sesión en NutriVida (distinto de Cliente, que son los datos del paciente)
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100, nullable = false, unique = true)
    private String username;

    // Se guarda cifrada con BCrypt
    @Column(length = 100, nullable = false)
    private String password;

    // ADMIN o USER
    @Column(length = 20, nullable = false)
    private String rol;
}
