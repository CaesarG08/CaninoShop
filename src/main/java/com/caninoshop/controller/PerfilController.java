package com.caninoshop.controller;

import com.caninoshop.domain.Usuario;
import com.caninoshop.service.PerfilService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.dao.DataIntegrityViolationException;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final PerfilService servicio;

    public PerfilController(PerfilService servicio) {
        this.servicio = servicio;
    }

    public static class FormularioPerfil {

        @NotBlank
        @Size(max = 100)
        private String nombre;
        @Size(max = 150)
        private String apellidos;
        @NotBlank
        @Email
        @Size(max = 150)
        private String correo;
        @Size(max = 20)
        private String telefono;
        private String direccion;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String v) {
            nombre = v;
        }

        public String getApellidos() {
            return apellidos;
        }

        public void setApellidos(String v) {
            apellidos = v;
        }

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String v) {
            correo = v;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String v) {
            telefono = v;
        }

        public String getDireccion() {
            return direccion;
        }

        public void setDireccion(String v) {
            direccion = v;
        }

        public static FormularioPerfil desde(Usuario u) {
            FormularioPerfil f = new FormularioPerfil();
            f.nombre = u.getNombre();
            f.apellidos = u.getApellidos();
            f.correo = u.getCorreo();
            f.telefono = u.getTelefono();
            f.direccion = u.getDireccion();
            return f;
        }
    }

    @GetMapping
    public String consultar(Authentication auth, Model model) {
        model.addAttribute("perfil", FormularioPerfil.desde(servicio.consultar(auth.getName())));
        return "perfil/editar";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("perfil") FormularioPerfil perfil,
            BindingResult resultado, Authentication auth, Model model,
            RedirectAttributes flash, HttpServletRequest request,
            HttpServletResponse response) {
        if (resultado.hasErrors()) {
            return "perfil/editar";
        }
        try {
            boolean cambioCorreo = servicio.actualizar(auth.getName(), perfil.getNombre(),
                    perfil.getApellidos(), perfil.getCorreo(), perfil.getTelefono(), perfil.getDireccion());
            if (cambioCorreo) {
                new SecurityContextLogoutHandler().logout(request, response, auth);
                flash.addFlashAttribute("todoOk", "Perfil actualizado. Inicie sesión con el nuevo correo.");
                return "redirect:/login";
            }
            flash.addFlashAttribute("todoOk", "Perfil actualizado correctamente.");
            return "redirect:/perfil";

        } catch (IllegalArgumentException ex) {

            model.addAttribute("error", ex.getMessage());
            return "perfil/editar";

        } catch (DataIntegrityViolationException ex) {

            model.addAttribute(
                    "error",
                    "El correo electrónico ya pertenece a otra cuenta.");

            return "perfil/editar";
        }

    }
}
