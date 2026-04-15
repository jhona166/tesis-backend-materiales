package org.example.repository;

import org.example.dto.AreaEspecificaDto;
import org.example.dto.AreaEstudioDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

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
    public void eliminarArea(Integer areaId) {
        jdbcTemplate.update("UPDATE preguntas_banco SET esp_id = NULL WHERE area_id = ?", areaId);
        jdbcTemplate.update("UPDATE preguntas_banco SET area_id = NULL WHERE area_id = ?", areaId);
        jdbcTemplate.update("DELETE FROM areas_especificas WHERE area_id = ?", areaId);
        jdbcTemplate.update("DELETE FROM areas_estudio WHERE area_id = ?", areaId);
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
    public void eliminarEspecifica(Integer espId) {
        jdbcTemplate.update("UPDATE preguntas_banco SET esp_id = NULL WHERE esp_id = ?", espId);
        jdbcTemplate.update("DELETE FROM areas_especificas WHERE esp_id = ?", espId);
    }
}