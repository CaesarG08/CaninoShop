
package com.caninoshop.service;

import com.caninoshop.domain.Rol;
import com.caninoshop.domain.Usuario;
import com.caninoshop.repository.RolRepository;
import com.caninoshop.repository.UsuarioRepository;
import jakarta.mail.MessagingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    @Value("${servidor.http}")
    private String servidor;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            CorreoService correoService) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoService = correoService;
    }

    // HU01: registrar un cliente y enviar el correo de activación.
    @Transactional(rollbackFor = MessagingException.class)
    public void crearUsuario(Usuario datos)
            throws MessagingException {

        String correo = datos.getCorreo() == null
                ? ""
                : datos.getCorreo().trim()
                        .toLowerCase(Locale.ROOT);

        if (correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio.");
        }

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado.");
        }

        String nombre = datos.getNombre() == null
                ? ""
                : datos.getNombre().trim();

        if (nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        String cedula = datos.getCedula() == null
                ? null
                : datos.getCedula().trim();

        if (cedula != null && cedula.isEmpty()) {
            cedula = null;
        }

        if (cedula != null
                && usuarioRepository.existsByCedula(cedula)) {
            throw new IllegalArgumentException(
                    "La cédula ya está registrada.");
        }

        String contrasena = datos.getPassword();

        if (contrasena == null
                || contrasena.length() < 8
                || contrasena.getBytes(
                        StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres "
                    + "y no superar 72 bytes.");
        }

        Rol rolCliente = rolRepository.findByRol("CLIENTE")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No existe el rol CLIENTE en MySQL."));

        // Generamos el token antes de guardar el usuario.
        String token = generarToken();
        long vencimiento = Instant.now()
                .plusSeconds(24 * 60 * 60)
                .getEpochSecond();

        // La contraseña original permanece cifrada con BCrypt.
        String contrasenaCifrada =
                passwordEncoder.encode(contrasena);

        // El token nunca se guarda en texto claro.
        String valorTemporal = "PENDIENTE|"
                + vencimiento
                + "|"
                + hashToken(token)
                + "|"
                + contrasenaCifrada;

        Usuario usuario = new Usuario();

        usuario.setCedula(cedula);
        usuario.setNombre(nombre);
        usuario.setApellidos(
                datos.getApellidos() == null
                ? null : datos.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(
                datos.getTelefono() == null
                ? null : datos.getTelefono().trim());
        usuario.setDireccion(
                datos.getDireccion() == null
                ? null : datos.getDireccion().trim());

        usuario.setPassword(valorTemporal);
        usuario.setActivo(false);
        usuario.setRol(rolCliente);

        // INSERT en la tabla usuario existente.
        usuarioRepository.saveAndFlush(usuario);

        // Enviar el correo mediante el servicio del profesor.
        enviarCorreoActivacion(usuario, token);
    }

    // Comprobar el enlace sin activar todavía la cuenta.
    @Transactional(readOnly = true)
    public void validarEnlace(Integer idUsuario, String token) {
        verificarEnlace(idUsuario, token);
    }

    // Activar la cuenta cuando el cliente confirme.
    @Transactional
    public void activarCuenta(Integer idUsuario, String token) {

        Usuario usuario = verificarEnlace(idUsuario, token);

        String[] partes = usuario.getPassword().split("\\|", 4);

        // Recuperar el hash BCrypt elegido al registrarse.
        usuario.setPassword(partes[3]);

        // Autorizar el inicio de sesión.
        usuario.setActivo(true);

        usuarioRepository.saveAndFlush(usuario);
    }

    // Verificar cuenta, token y vencimiento.
    private Usuario verificarEnlace(
            Integer idUsuario,
            String token) {

        if (idUsuario == null
                || idUsuario <= 0
                || token == null
                || token.isBlank()
                || token.length() > 128) {
            throw new IllegalArgumentException(
                    "El enlace de activación no es válido.");
        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El enlace de activación no es válido."));

        if (usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "La cuenta ya está activa.");
        }

        String valor = usuario.getPassword();

        if (valor == null || !valor.startsWith("PENDIENTE|")) {
            throw new IllegalArgumentException(
                    "La cuenta no tiene una activación pendiente.");
        }

        String[] partes = valor.split("\\|", 4);

        if (partes.length != 4
                || partes[2].length() != 64
                || !partes[3].matches(
                        "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")) {
            throw new IllegalArgumentException(
                    "Los datos de activación no son válidos.");
        }

        long vencimiento;

        try {
            vencimiento = Long.parseLong(partes[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El enlace de activación no es válido.");
        }

        if (Instant.now().getEpochSecond() >= vencimiento) {
            throw new IllegalArgumentException(
                    "El enlace de activación ha vencido.");
        }

        byte[] hashGuardado =
                partes[2].getBytes(StandardCharsets.US_ASCII);

        byte[] hashRecibido =
                hashToken(token).getBytes(StandardCharsets.US_ASCII);

        if (!MessageDigest.isEqual(hashGuardado, hashRecibido)) {
            throw new IllegalArgumentException(
                    "El enlace de activación no es válido.");
        }

        return usuario;
    }

    // Crear 32 bytes aleatorios para el enlace.
    private String generarToken() {

        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Obtener el hash SHA-256 del token.
    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] resultado = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(resultado);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "No fue posible generar el hash.", e);
        }
    }

    // Enviar el enlace de activación por correo electrónico.
    private void enviarCorreoActivacion(
            Usuario usuario,
            String token) throws MessagingException {

        String base = servidor.endsWith("/")
                ? servidor.substring(0, servidor.length() - 1)
                : servidor;

        String enlace = base
                + "/registro/activar/"
                + usuario.getIdUsuario()
                + "/"
                + token;

        String nombreSeguro =
                HtmlUtils.htmlEscape(usuario.getNombre());

        String contenido =
                "<h2>Bienvenido a CaninoShop</h2>"
                + "<p>Hola, " + nombreSeguro + ".</p>"
                + "<p>Gracias por registrarte en nuestra tienda.</p>"
                + "<p>Para activar tu cuenta, abre este enlace:</p>"
                + "<p><a href=\"" + enlace + "\">"
                + "Activar mi cuenta</a></p>"
                + "<p>El enlace vence en 24 horas.</p>"
                + "<p>Si no realizaste este registro, "
                + "puedes ignorar el mensaje.</p>"
                + "<hr><p>Equipo CaninoShop</p>";

        correoService.enviarCorreoHtml(
                usuario.getCorreo(),
                "CaninoShop - Activación de cuenta",
                contenido);
    }
}
