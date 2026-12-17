
package com.caninoshop.service;

import com.caninoshop.domain.Rol;
import com.caninoshop.domain.Usuario;
import com.caninoshop.repository.RolRepository;
import com.caninoshop.repository.UsuarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdministracionUsuariosService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;

    public AdministracionUsuariosService(
            UsuarioRepository usuarios,
            RolRepository roles) {

        this.usuarios = usuarios;
        this.roles = roles;
    }

    // Consultar todos los usuarios registrados
    @Transactional(readOnly = true)
    public List<Usuario> listar() {

        return usuarios.findAll();
    }

    // Consultar los roles existentes
    @Transactional(readOnly = true)
    public List<Rol> roles() {

        return roles.findAll();
    }

    // Asignar un rol a un usuario
    @Transactional
    public void cambiarRol(
            Integer idUsuario,
            Integer idRol,
            String administrador) {

        // Buscar el usuario que se desea modificar
        Usuario usuario = usuarios.findById(idUsuario)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no existe."));

        // Buscar el rol seleccionado
        Rol rol = roles.findById(idRol)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El rol seleccionado no existe."));

        // Validar los roles del proyecto
        if (!List.of("ADMIN", "ENCARGADO", "CLIENTE")
                .contains(rol.getRol())) {

            throw new IllegalArgumentException(
                    "Rol no permitido para CaninoShop.");
        }

        // Impedir que el administrador se quite su propio rol
        if (usuario.getCorreo().equalsIgnoreCase(administrador)
                && !"ADMIN".equals(rol.getRol())) {

            throw new IllegalArgumentException(
                    "No puede quitarse su propio rol de administrador.");
        }

        // Proteger el último administrador activo
        boolean esAdministrador =
                usuario.getRol() != null
                && "ADMIN".equals(usuario.getRol().getRol());

        boolean seQuitaRolAdmin =
                !"ADMIN".equals(rol.getRol());

        if (esAdministrador
                && usuario.isActivo()
                && seQuitaRolAdmin
                && usuarios.countByRol_RolAndActivoTrue("ADMIN") <= 1) {

            throw new IllegalArgumentException(
                    "No se puede quitar el rol al último administrador activo.");
        }

        // Asignar el nuevo rol
        usuario.setRol(rol);

        // Guardar en MySQL
        usuarios.save(usuario);
    }
}
