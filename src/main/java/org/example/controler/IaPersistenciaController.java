package org.example.controler;

import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.IaInteraccionDto;
import org.example.dto.IaInteraccionRequest;
import org.example.dto.IaResumenDto;
import org.example.security.AuthContext;
import org.example.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.List;

@RestController
@RequestMapping("/api/ia-persistencia")
public class IaPersistenciaController {

    private final JdbcTemplate jdbcTemplate;

    public IaPersistenciaController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private AuthUser auth(HttpServletRequest req) {
        return (AuthUser) req.getAttribute(AuthContext.REQ_ATTR_USER);
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody IaInteraccionRequest body, HttpServletRequest req) {
        AuthUser au = auth(req);

        if (au == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
        }

        String usuario = ((au.nombre() == null ? "" : au.nombre()) + " " +
                (au.apellido() == null ? "" : au.apellido())).trim();

        if (usuario.isBlank()) {
            usuario = au.correo();
        }

        String rol = au.rol() == null ? "SIN_ROL" : au.rol();

        String modulo = body.getModulo() == null || body.getModulo().isBlank()
                ? "IA"
                : body.getModulo().trim().toUpperCase();

        String tipo = body.getTipo() == null || body.getTipo().isBlank()
                ? "Interacción registrada"
                : body.getTipo().trim();

        String sql = """
            INSERT INTO ia_interacciones
            (usu_id, usuario, rol, modulo, tipo,
             tiempo_asistente_ms, tiempo_preguntas_ms, tiempo_openalex_ms,
             cantidad_preguntas, cantidad_resultados, prompt_consulta, detalle)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        jdbcTemplate.update(
                sql,
                au.id(),
                usuario,
                rol,
                modulo,
                tipo,
                body.getTiempoAsistenteMs() == null ? 0 : body.getTiempoAsistenteMs(),
                body.getTiempoPreguntasMs() == null ? 0 : body.getTiempoPreguntasMs(),
                body.getTiempoOpenalexMs() == null ? 0 : body.getTiempoOpenalexMs(),
                body.getCantidadPreguntas() == null ? 0 : body.getCantidadPreguntas(),
                body.getCantidadResultados() == null ? 0 : body.getCantidadResultados(),
                body.getPromptConsulta(),
                body.getDetalle()
        );

        return ResponseEntity.ok().build();
    }

    @GetMapping("/listar")
    public ResponseEntity<?> listar(HttpServletRequest req) {
        AuthUser au = auth(req);

        if (au == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
        }

        if (!au.esProfesorOAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No permitido");
        }

        String sql = """
            SELECT id, usuario, rol, modulo, tipo,
                   tiempo_asistente_ms, tiempo_preguntas_ms, tiempo_openalex_ms,
                   cantidad_preguntas, cantidad_resultados,
                   prompt_consulta, detalle, fecha_hora
            FROM ia_interacciones
            ORDER BY fecha_hora DESC
        """;

        List<IaInteraccionDto> lista = jdbcTemplate.query(sql, (rs, rowNum) -> {
            IaInteraccionDto dto = new IaInteraccionDto();

            dto.setId(rs.getInt("id"));
            dto.setUsuario(rs.getString("usuario"));
            dto.setRol(rs.getString("rol"));
            dto.setModulo(rs.getString("modulo"));
            dto.setTipo(rs.getString("tipo"));
            dto.setTiempoAsistenteMs(rs.getInt("tiempo_asistente_ms"));
            dto.setTiempoPreguntasMs(rs.getInt("tiempo_preguntas_ms"));
            dto.setTiempoOpenalexMs(rs.getInt("tiempo_openalex_ms"));
            dto.setCantidadPreguntas(rs.getInt("cantidad_preguntas"));
            dto.setCantidadResultados(rs.getInt("cantidad_resultados"));
            dto.setPromptConsulta(rs.getString("prompt_consulta"));
            dto.setDetalle(rs.getString("detalle"));

            Timestamp fecha = rs.getTimestamp("fecha_hora");
            dto.setFechaHora(fecha != null ? fecha.toLocalDateTime() : null);

            return dto;
        });

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/resumen")
    public ResponseEntity<?> resumen(HttpServletRequest req) {
        AuthUser au = auth(req);

        if (au == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
        }

        if (!au.esProfesorOAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No permitido");
        }

        String sql = """
            SELECT
                COUNT(*) AS total,
                COALESCE(AVG(tiempo_asistente_ms), 0) AS prom_asistente,
                COALESCE(AVG(tiempo_preguntas_ms), 0) AS prom_preguntas,
                COALESCE(AVG(tiempo_openalex_ms), 0) AS prom_openalex,
                COALESCE(AVG(cantidad_preguntas), 0) AS prom_cantidad_preguntas,
                COALESCE(AVG(cantidad_resultados), 0) AS prom_resultados
            FROM ia_interacciones
        """;

        IaResumenDto resumen = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            IaResumenDto dto = new IaResumenDto();

            dto.setTotalInteracciones(rs.getInt("total"));
            dto.setPromedioAsistenteMs(rs.getDouble("prom_asistente"));
            dto.setPromedioPreguntasMs(rs.getDouble("prom_preguntas"));
            dto.setPromedioOpenalexMs(rs.getDouble("prom_openalex"));
            dto.setPromedioCantidadPreguntas(rs.getDouble("prom_cantidad_preguntas"));
            dto.setPromedioResultadosOpenalex(rs.getDouble("prom_resultados"));

            return dto;
        });

        return ResponseEntity.ok(resumen);
    }
}