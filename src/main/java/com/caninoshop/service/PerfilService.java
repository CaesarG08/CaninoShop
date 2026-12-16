package com.caninoshop.service;

import com.caninoshop.domain.Usuario;
import com.caninoshop.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilService {

    private final UsuarioRepository usuarios;

    public PerfilService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public Usuario consultar(String correo) {
        return usuarios.findByCorreoAndActivoTrue(correo)
                .orElseThrow(() -> new IllegalArgumentException("La cuenta no está disponible."));
    }

    @Transactional
    public boolean actualizar(String correoActual, String nombre, String apellidos,
            String correoNuevo, String telefono, String direccion) {
        Usuario usuario = consultar(correoActual);
        String nuevo = correoNuevo == null ? "" : correoNuevo.trim().toLowerCase(java.util.Locale.ROOT);
        if (nuevo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        if (!usuario.getCorreo().equalsIgnoreCase(nuevo)
                && usuarios.existsByCorreoIgnoreCase(nuevo)) {

            throw new IllegalArgumentException(
                    "El correo ya pertenece a otra cuenta.");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        boolean cambioCorreo = !usuario.getCorreo().equals(nuevo);
        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos == null ? null : apellidos.trim());
        usuario.setCorreo(nuevo);
        usuario.setTelefono(telefono == null ? null : telefono.trim());
        usuario.setDireccion(direccion == null ? null : direccion.trim());
        // Ni el rol, ni el estado, ni la contraseña pueden cambiarse desde el perfil.

        usuarios.saveAndFlush(usuario);
        return cambioCorreo;
    }
}
