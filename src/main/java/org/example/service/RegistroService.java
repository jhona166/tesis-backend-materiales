package org.example.service;

import org.example.dto.RegistroRequest;
import org.example.repository.IUsuarioRepository;
import org.example.repository.modelo.User;
import org.example.util.PasswordStrengthValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RegistroService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.public.base-url:http://localhost}")
    private String publicBaseUrl;

    @Value("${app.email.verification.enabled:true}")
    private boolean emailVerificationEnabled;

    public RegistroService(
            IUsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public void registrar(RegistroRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("La solicitud de registro es obligatoria.");
        }

        if (req.getCorreo() == null || req.getCorreo().trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        String correo = req.getCorreo().trim().toLowerCase();

        if (usuarioRepository.existePorCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        if (req.getNombre() == null || req.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (req.getApellido() == null || req.getApellido().trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }

        if (req.getRol() == null || req.getRol().trim().isEmpty()) {
            throw new IllegalArgumentException("El rol es obligatorio.");
        }

        PasswordStrengthValidator.validar(req.getPassword());

        String rol = req.getRol().trim().toUpperCase();

        User u = new User();
        u.setNombre(req.getNombre().trim());
        u.setApellido(req.getApellido().trim());
        u.setCorreo(correo);
        u.setContrasenia(passwordEncoder.encode(req.getPassword()));
        u.setRol(rol);

        if (req.getSemestre() != null && !req.getSemestre().trim().isEmpty()) {
            u.setSemestre(req.getSemestre().trim().toUpperCase());
        } else {
            u.setSemestre(null);
        }

        u.setAprobadoPor(null);
        u.setAprobadoAt(null);
        u.setRechazoMotivo(null);
        u.setComentario(null);
        u.setResetToken(null);
        u.setResetExpira(null);

        if (!emailVerificationEnabled) {
            u.setEmailVerificado(true);
            u.setVerificationToken(null);
            u.setVerificationExpira(null);

            if ("PROFESOR".equals(rol) || "DOCENTE".equals(rol)) {
                u.setEstado("PENDIENTE_APROBACION");
            } else {
                u.setEstado("ACTIVO");
            }

            usuarioRepository.insertar(u);
            return;
        }

        String token = UUID.randomUUID().toString();

        u.setEmailVerificado(false);
        u.setEstado("PENDIENTE_VERIFICACION");
        u.setVerificationToken(token);
        u.setVerificationExpira(LocalDateTime.now().plusHours(24));

        usuarioRepository.insertar(u);

        String link = construirLinkVerificacion(token);

        emailService.enviarCorreo(
                u.getCorreo(),
                "Verifica tu cuenta",
                "Hola " + u.getNombre() + ". Le damos la bienvenida a la Librería Digital de Ingeniería en Materiales.\n\n"
                        + "Haz clic en el siguiente enlace para verificar tu correo:\n"
                        + link
        );
    }

    public String verificarCorreo(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("El token es obligatorio.");
        }

        User u = usuarioRepository.buscarPorToken(token.trim());

        if (u == null) {
            throw new IllegalArgumentException("Token inválido.");
        }

        if (u.getVerificationExpira() == null || LocalDateTime.now().isAfter(u.getVerificationExpira())) {
            throw new IllegalArgumentException("El token ha expirado.");
        }

        u.setEmailVerificado(true);
        u.setVerificationToken(null);
        u.setVerificationExpira(null);

        String rol = normalizar(u.getRol());

        if ("PROFESOR".equals(rol) || "DOCENTE".equals(rol)) {
            u.setEstado("PENDIENTE_APROBACION");
            usuarioRepository.actualizar(u);

            emailService.enviarCorreo(
                    "libreriadigitalim@gmail.com",
                    "Aprobación pendiente de profesor",
                    "El usuario " + u.getNombre() + " " + u.getApellido()
                            + " (" + u.getCorreo() + ") ha verificado su correo y está pendiente de aprobación."
            );

            return "Correo verificado correctamente. Tu cuenta docente está pendiente de aprobación por el administrador.";
        }

        u.setEstado("ACTIVO");
        usuarioRepository.actualizar(u);

        return "Correo verificado correctamente. Tu cuenta ya está activa.";
    }

    public void solicitarRecuperacion(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        String correoNormalizado = correo.trim().toLowerCase();
        User u = usuarioRepository.buscarPorCorreo(correoNormalizado);

        if (u == null) {
            return;
        }

        String token = UUID.randomUUID().toString();
        u.setResetToken(token);
        u.setResetExpira(LocalDateTime.now().plusHours(1));
        usuarioRepository.actualizar(u);

        String link = construirLinkRecuperacion(token);

        emailService.enviarCorreo(
                u.getCorreo(),
                "Recuperación de contraseña",
                "Hola " + (u.getNombre() != null ? u.getNombre() : "") + ",\n\n"
                        + "Haz clic en el siguiente enlace para restablecer tu contraseña:\n"
                        + link + "\n\n"
                        + "Este enlace expira en 1 hora."
        );
    }

    public void restablecerContrasenia(String token, String nuevaContrasenia) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("El token es obligatorio.");
        }

        if (nuevaContrasenia == null || nuevaContrasenia.trim().isEmpty()) {
            throw new IllegalArgumentException("La nueva contraseña es obligatoria.");
        }

        PasswordStrengthValidator.validar(nuevaContrasenia);

        User u = usuarioRepository.buscarPorResetToken(token.trim());

        if (u == null) {
            throw new IllegalArgumentException("Token inválido.");
        }

        if (u.getResetExpira() == null || LocalDateTime.now().isAfter(u.getResetExpira())) {
            throw new IllegalArgumentException("El token ha expirado.");
        }

        u.setContrasenia(passwordEncoder.encode(nuevaContrasenia.trim()));
        u.setResetToken(null);
        u.setResetExpira(null);

        usuarioRepository.actualizar(u);
    }

    public List<User> listarProfesoresPendientes() {
        return usuarioRepository.buscarPendientesProfesores();
    }

    public void aprobarProfesor(Integer userId, Integer adminId, String comentario) {
        User u = usuarioRepository.buscarPorId(userId);

        if (u == null) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        u.setEstado("ACTIVO");
        u.setAprobadoPor(adminId);
        u.setAprobadoAt(LocalDateTime.now());
        u.setRechazoMotivo(null);
        u.setComentario(comentario != null && !comentario.isBlank() ? comentario.trim() : null);

        usuarioRepository.actualizar(u);

        emailService.enviarCorreo(
                u.getCorreo(),
                "Cuenta aprobada",
                "Hola " + u.getNombre() + ",\n\nTu cuenta de profesor ha sido aprobada correctamente."
        );
    }

    public void rechazarProfesor(Integer userId, Integer adminId, String motivo) {
        User u = usuarioRepository.buscarPorId(userId);

        if (u == null) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        u.setEstado("RECHAZADO");
        u.setAprobadoPor(adminId);
        u.setAprobadoAt(LocalDateTime.now());
        u.setRechazoMotivo(motivo != null && !motivo.isBlank() ? motivo.trim() : null);

        usuarioRepository.actualizar(u);

        emailService.enviarCorreo(
                u.getCorreo(),
                "Solicitud rechazada",
                "Hola " + u.getNombre() + ",\n\nTu solicitud fue rechazada."
                        + (motivo != null && !motivo.isBlank() ? "\nMotivo: " + motivo : "")
        );
    }

    private String construirLinkVerificacion(String token) {
        String base = publicBaseUrl != null ? publicBaseUrl.trim() : "http://localhost";

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/verificar-email?token=" + token;
    }

    private String construirLinkRecuperacion(String token) {
        String base = publicBaseUrl != null ? publicBaseUrl.trim() : "http://localhost";

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/recuperar-contrasena?token=" + token;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }
}