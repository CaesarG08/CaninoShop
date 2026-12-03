
package com.caninoshop.controller;

import com.caninoshop.domain.Usuario;
import com.caninoshop.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    private static final Logger LOGGER =
            Logger.getLogger(RegistroController.class.getName());

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/nuevo";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(
            @Valid @ModelAttribute("usuario") Usuario usuario,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "error", "Revise los datos obligatorios.");
            return "registro/nuevo";
        }

        try {
            registroService.crearUsuario(usuario);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Registro realizado. Revise su correo "
                    + "electrónico para activar su cuenta.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "registro/nuevo";

        } catch (DataIntegrityViolationException e) {
            model.addAttribute(
                    "error",
                    "El correo o la cédula ya está registrado.");
            return "registro/nuevo";

        } catch (MessagingException | MailException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "No se pudo enviar el correo de activación.", e);

            model.addAttribute(
                    "error",
                    "No fue posible enviar el correo de activación. "
                    + "Revise la configuración del correo.");
            return "registro/nuevo";
        }
    }

    // Muestra la página que confirma el enlace recibido.
    @GetMapping("/activar/{idUsuario}/{token}")
    public String mostrarActivacion(
            @PathVariable("idUsuario") Integer idUsuario,
            @PathVariable("token") String token,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            registroService.validarEnlace(idUsuario, token);

            model.addAttribute("idUsuario", idUsuario);
            model.addAttribute("token", token);

            return "registro/activa";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorActivacion", e.getMessage());

            return "redirect:/login";
        }
    }

    // Activa la cuenta después de confirmar el formulario.
    @PostMapping("/activar")
    public String confirmarActivacion(
            @RequestParam("idUsuario") Integer idUsuario,
            @RequestParam("token") String token,
            RedirectAttributes redirectAttributes) {

        try {
            registroService.activarCuenta(idUsuario, token);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Cuenta activada correctamente. "
                    + "Ya puede iniciar sesión.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorActivacion", e.getMessage());
        }

        return "redirect:/login";
    }
}
