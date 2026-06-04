package org.example.service;

import org.example.repository.IHistoryRepository;
import org.example.repository.ITraceRepository;
import org.example.repository.IUserResourceRepository;
import org.example.repository.IUsuarioRepository;
import org.example.repository.PreguntaApoyoEstudianteRepository;
import org.example.repository.modelo.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ITraceRepository traceRepository;
    private final IHistoryRepository historyRepository;
    private final IUserResourceRepository userResourceRepository;
    private final PreguntaApoyoEstudianteRepository preguntaApoyoEstudianteRepository;

    @Value("${app.email.verification.enabled:true}")
    private boolean emailVerificationEnabled;

    public UsuarioServiceImpl(IUsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder,
                              ITraceRepository traceRepository,
                              IHistoryRepository historyRepository,
                              IUserResourceRepository userResourceRepository,
                              PreguntaApoyoEstudianteRepository preguntaApoyoEstudianteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.traceRepository = traceRepository;
        this.historyRepository = historyRepository;
        this.userResourceRepository = userResourceRepository;
        this.preguntaApoyoEstudianteRepository = preguntaApoyoEstudianteRepository;
    }

    @Override
    public void crear(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }

        if (user.getCorreo() == null || user.getCorreo().trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        String correo = user.getCorreo().trim().toLowerCase();
        User existente = usuarioRepository.buscarPorCorreo(correo);

        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
        }

        user.setCorreo(correo);

        if (user.getContrasenia() == null || user.getContrasenia().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        if (!esHashBCrypt(user.getContrasenia())) {
            user.setContrasenia(passwordEncoder.encode(user.getContrasenia()));
        }

        usuarioRepository.insertar(user);
    }

    @Override
    public void actualizar(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }

        if (user.getCorreo() != null) {
            user.setCorreo(user.getCorreo().trim().toLowerCase());
        }

        if (user.getContrasenia() != null && !user.getContrasenia().isBlank()) {
            if (!esHashBCrypt(user.getContrasenia())) {
                user.setContrasenia(passwordEncoder.encode(user.getContrasenia()));
            }
        }

        usuarioRepository.actualizar(user);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        User existente = usuarioRepository.buscarPorId(id);

        if (existente == null) {
            throw new IllegalArgumentException("No existe el usuario con id: " + id);
        }

        traceRepository.deleteByUsuarioId(id);
        historyRepository.deleteByUsuarioId(id);
        userResourceRepository.deleteByUsuarioId(id);
        preguntaApoyoEstudianteRepository.deleteByUsuarioId(id);

        usuarioRepository.eliminar(id);
    }

    @Override
    public User buscarPorId(Integer id) {
        return usuarioRepository.buscarPorId(id);
    }

    @Override
    public List<User> buscarTodos() {
        return usuarioRepository.buscarTodos();
    }

    @Override
    public List<User> buscarPorNombre(String nombre) {
        return usuarioRepository.buscarPorNombre(nombre);
    }

    @Override
    public List<User> buscarPorRol(String rol) {
        return usuarioRepository.buscarPorRol(rol);
    }

    @Override
    public User buscarPorCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return null;
        }

        return usuarioRepository.buscarPorCorreo(correo.trim().toLowerCase());
    }

    @Override
    public User login(String correo, String contrasenia) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        if (contrasenia == null || contrasenia.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        User u = usuarioRepository.buscarPorCorreo(correo.trim().toLowerCase());

        if (u == null) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        String guardada = u.getContrasenia();

        if (guardada == null || guardada.isBlank()) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        boolean passwordOk;

        if (esHashBCrypt(guardada)) {
            passwordOk = passwordEncoder.matches(contrasenia, guardada);
        } else {
            passwordOk = guardada.equals(contrasenia);

            if (passwordOk) {
                u.setContrasenia(passwordEncoder.encode(contrasenia));
                usuarioRepository.actualizar(u);
            }
        }

        if (!passwordOk) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        validarCuentaParaLogin(u);

        return u;
    }

    private void validarCuentaParaLogin(User u) {
        String estado = norm(u.getEstado());
        String rol = norm(u.getRol());
        boolean emailVerificado = Boolean.TRUE.equals(u.getEmailVerificado());

        if ("RECHAZADO".equals(estado)) {
            throw new IllegalArgumentException("Tu solicitud fue rechazada.");
        }

        if (emailVerificationEnabled) {
            if ("PENDIENTE_VERIFICACION".equals(estado) || !emailVerificado) {
                throw new IllegalArgumentException("Debes verificar tu correo antes de iniciar sesión.");
            }
        }

        if (("PROFESOR".equals(rol) || "DOCENTE".equals(rol))
                && "PENDIENTE_APROBACION".equals(estado)) {
            throw new IllegalArgumentException("Tu cuenta docente está pendiente de aprobación.");
        }

        if (!estado.isBlank()
                && !"ACTIVO".equals(estado)
                && !"PENDIENTE_VERIFICACION".equals(estado)) {
            throw new IllegalArgumentException("Tu cuenta no está activa.");
        }
    }

    private boolean esHashBCrypt(String value) {
        if (value == null) {
            return false;
        }

        return value.startsWith("$2a$")
                || value.startsWith("$2b$")
                || value.startsWith("$2y$");
    }

    private String norm(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }
}