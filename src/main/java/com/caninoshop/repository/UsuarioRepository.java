
package com.caninoshop.repository;

import com.caninoshop.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Integer> {

    // Consulta por correo exacto
    Optional<Usuario> findByCorreo(String correo);

    // Consulta usuarios activos
    Optional<Usuario> findByCorreoAndActivoTrue(String correo);

    // Autenticación sin distinguir mayúsculas
    Optional<Usuario> findByCorreoIgnoreCaseAndActivoTrue(
            String correo);

    // Verificación de correo existente
    boolean existsByCorreo(String correo);

    // Verificación sin distinguir mayúsculas
    boolean existsByCorreoIgnoreCase(String correo);

    // Verificación de cédula duplicada
    boolean existsByCedula(String cedula);

    // Contar administradores activos
    long countByRol_RolAndActivoTrue(String rol);
}
