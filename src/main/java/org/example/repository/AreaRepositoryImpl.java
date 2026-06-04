package org.example.repository;

import org.example.dto.AreaEspecificaDto;
import org.example.dto.AreaEstudioDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class AreaRepositoryImpl implements IAreaRepository {

    private final JdbcTemplate jdbcTemplate;

    public AreaRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<AreaEstudioDto> listarAreas() {
        String sql = """
                SELECT area_id AS id, area_nombre AS nombre
                FROM areas_estudio
                ORDER BY area_nombre
                """;
        return jdbcTemplate.query(sql, (rs, rn) -> {
            AreaEstudioDto dto = new AreaEstudioDto();
            dto.setId(rs.getInt("id"));
            dto.setNombre(rs.getString("nombre"));
            return dto;
        });
    }

    @Override
    public AreaEstudioDto crearArea(String nombre) {
        String sql = "INSERT INTO areas_estudio (area_nombre) VALUES (?)";
        KeyHolder key = new GeneratedKeyHolder();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            return ps;
        }, key);

        Number id = key.getKey();
        AreaEstudioDto dto = new AreaEstudioDto();
        dto.setId(id != null ? id.intValue() : null);
        dto.setNombre(nombre);
        return dto;
    }

    @Override
    public AreaEstudioDto actualizarArea(Integer areaId, String nombre) {
        int updated = jdbcTemplate.update(
                "UPDATE areas_estudio SET area_nombre = ? WHERE area_id = ?",
                nombre, areaId
        );

        if (updated == 0) {
            throw new IllegalArgumentException("El área no existe");
        }

        AreaEstudioDto dto = new AreaEstudioDto();
        dto.setId(areaId);
        dto.setNombre(nombre);
        return dto;
    }

    @Override
    @Transactional
    public void eliminarArea(Integer areaId) {
        /*
         * IMPORTANTE:
         * Primero se desvinculan las preguntas para que NO se borren.
         * La pregunta queda guardada con area_id = NULL y esp_id = NULL.
         */
        jdbcTemplate.update("UPDATE preguntas_banco SET esp_id = NULL WHERE area_id = ? OR esp_id IN (SELECT esp_id FROM areas_especificas WHERE area_id = ?)", areaId, areaId);
        jdbcTemplate.update("UPDATE preguntas_banco SET area_id = NULL WHERE area_id = ?", areaId);

        jdbcTemplate.update("UPDATE preguntas_apoyo_estudiante SET esp_id = NULL WHERE area_id = ? OR esp_id IN (SELECT esp_id FROM areas_especificas WHERE area_id = ?)", areaId, areaId);
        jdbcTemplate.update("UPDATE preguntas_apoyo_estudiante SET area_id = NULL WHERE area_id = ?", areaId);

        jdbcTemplate.update("DELETE FROM areas_especificas WHERE area_id = ?", areaId);

        int deleted = jdbcTemplate.update("DELETE FROM areas_estudio WHERE area_id = ?", areaId);
        if (deleted == 0) {
            throw new IllegalArgumentException("El área no existe");
        }
    }

    @Override
    public List<AreaEspecificaDto> listarEspecificas(Integer areaId) {
        String sql = """
                SELECT esp_id AS id, area_id AS areaId, esp_nombre AS nombre
                FROM areas_especificas
                WHERE area_id = ?
                ORDER BY esp_nombre
                """;
        return jdbcTemplate.query(sql, (rs, rn) -> {
            AreaEspecificaDto dto = new AreaEspecificaDto();
            dto.setId(rs.getInt("id"));
            dto.setAreaId(rs.getInt("areaId"));
            dto.setNombre(rs.getString("nombre"));
            return dto;
        }, areaId);
    }

    @Override
    public AreaEspecificaDto crearEspecifica(Integer areaId, String nombre) {
        String sql = "INSERT INTO areas_especificas (area_id, esp_nombre) VALUES (?, ?)";
        KeyHolder key = new GeneratedKeyHolder();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, areaId);
            ps.setString(2, nombre);
            return ps;
        }, key);

        Number id = key.getKey();
        AreaEspecificaDto dto = new AreaEspecificaDto();
        dto.setId(id != null ? id.intValue() : null);
        dto.setAreaId(areaId);
        dto.setNombre(nombre);
        return dto;
    }

    @Override
    public AreaEspecificaDto actualizarEspecifica(Integer espId, String nombre) {
        int updated = jdbcTemplate.update(
                "UPDATE areas_especificas SET esp_nombre = ? WHERE esp_id = ?",
                nombre, espId
        );

        if (updated == 0) {
            throw new IllegalArgumentException("El área específica no existe");
        }

        return jdbcTemplate.queryForObject("""
                SELECT esp_id AS id, area_id AS areaId, esp_nombre AS nombre
                FROM areas_especificas
                WHERE esp_id = ?
                """, (rs, rn) -> {
            AreaEspecificaDto dto = new AreaEspecificaDto();
            dto.setId(rs.getInt("id"));
            dto.setAreaId(rs.getInt("areaId"));
            dto.setNombre(rs.getString("nombre"));
            return dto;
        }, espId);
    }

    @Override
    @Transactional
    public void eliminarEspecifica(Integer espId) {
        /*
         * IMPORTANTE:
         * La pregunta NO se elimina. Solo se desvincula del área específica.
         */
        jdbcTemplate.update("UPDATE preguntas_banco SET esp_id = NULL WHERE esp_id = ?", espId);
        jdbcTemplate.update("UPDATE preguntas_apoyo_estudiante SET esp_id = NULL WHERE esp_id = ?", espId);

        int deleted = jdbcTemplate.update("DELETE FROM areas_especificas WHERE esp_id = ?", espId);
        if (deleted == 0) {
            throw new IllegalArgumentException("El área específica no existe");
        }
    }
}
