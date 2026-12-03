package com.caninoshop.controller;

import com.caninoshop.service.AdministracionUsuariosService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {
    private final AdministracionUsuariosService servicio;
    public UsuarioController(AdministracionUsuariosService servicio){this.servicio=servicio;}

    @GetMapping("/listado")
    public String listado(Model model){
        model.addAttribute("usuarios",servicio.listar());
        model.addAttribute("roles",servicio.roles());
        return "usuario/listado";
    }

    @PostMapping("/asignarRol")
    public String asignarRol(@RequestParam Integer idUsuario, @RequestParam Integer idRol,
                            Authentication auth, RedirectAttributes flash){
        try {
            servicio.cambiarRol(idUsuario,idRol,auth.getName());
            flash.addFlashAttribute("todoOk","Rol asignado correctamente. El usuario deberá iniciar sesión de nuevo para actualizar sus permisos.");
        }catch(IllegalArgumentException ex){
            flash.addFlashAttribute("error",ex.getMessage());
        }
        return "redirect:/usuario/listado";
    }
}
