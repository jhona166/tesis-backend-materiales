package org.example.repository;

import org.example.dto.AreaEspecificaDto;
import org.example.dto.AreaEstudioDto;

import java.util.List;

public interface IAreaRepository {
    List<AreaEstudioDto> listarAreas();
    AreaEstudioDto crearArea(String nombre);
    AreaEstudioDto actualizarArea(Integer areaId, String nombre);
    void eliminarArea(Integer areaId);

    List<AreaEspecificaDto> listarEspecificas(Integer areaId);
    AreaEspecificaDto crearEspecifica(Integer areaId, String nombre);
    AreaEspecificaDto actualizarEspecifica(Integer espId, String nombre);
    void eliminarEspecifica(Integer espId);
}
