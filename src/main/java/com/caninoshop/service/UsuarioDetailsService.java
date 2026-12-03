
package com.caninoshop.service;

import com.caninoshop.domain.Usuario;
import com.caninoshop.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        if (correo == null || correo.isBlank()) {

            throw new UsernameNotFoundException(
                    "Cuenta no encontrada");
        }

        // Buscar por correo sin distinguir mayúsculas
        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCaseAndActivoTrue(
                        correo.trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Cuenta no encontrada"));

        // Comprobar que el usuario tiene un rol
        if (usuario.getRol() == null) {

            throw new UsernameNotFoundException(
                    "Cuenta sin rol asignado");
        }

        // Convertir el rol de MySQL en una autoridad
        String autoridad = "ROLE_"
                + usuario.getRol().getRol();

        // Devolver los datos para Spring Security
        return new User(
                usuario.getCorreo(),
                usuario.getPassword(),
                List.of(new SimpleGrantedAuthority(autoridad))
        );
    }
}
