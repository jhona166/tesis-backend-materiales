package org.example.service;

import org.example.dto.AreaEspecificaDto;
import org.example.dto.AreaEstudioDto;
import org.example.repository.IAreaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AreaServiceImpl implements IAreaService {

    private final IAreaRepository repo;

    public AreaServiceImpl(IAreaRepository repo) {
        this.repo = repo;
    }

    private String cleanNombre(String nombre) {
        if (nombre == null) return null;
        String n = nombre.trim();
        return n.isEmpty() ? null : n;
    }

    @Override
    public List<AreaEstudioDto> listarAreas() {
        return repo.listarAreas();
    }

    @Override
    public AreaEstudioDto crearArea(String nombre) {
        String n = cleanNombre(nombre);
        if (n == null) throw new IllegalArgumentException("Nombre de área requerido");
        return repo.crearArea(n);
    }

    @Override
    public AreaEstudioDto actualizarArea(Integer areaId, String nombre) {
        if (areaId == null) throw new IllegalArgumentException("areaId requerido");
        String n = cleanNombre(nombre);
        if (n == null) throw new IllegalArgumentException("Nombre de área requerido");
        return repo.actualizarArea(areaId, n);
    }

    @Override
    public void eliminarArea(Integer areaId) {
        if (areaId == null) throw new IllegalArgumentException("areaId requerido");
        repo.eliminarArea(areaId);
    }

    @Override
    public List<AreaEspecificaDto> listarEspecificas(Integer areaId) {
        if (areaId == null) throw new IllegalArgumentException("areaId requerido");
        return repo.listarEspecificas(areaId);
    }

    @Override
    public AreaEspecificaDto crearEspecifica(Integer areaId, String nombre) {
        if (areaId == null) throw new IllegalArgumentException("areaId requerido");
        String n = cleanNombre(nombre);
        if (n == null) throw new IllegalArgumentException("Nombre de área específica requerido");
        return repo.crearEspecifica(areaId, n);
    }

    @Override
    public AreaEspecificaDto actualizarEspecifica(Integer espId, String nombre) {
        if (espId == null) throw new IllegalArgumentException("espId requerido");
        String n = cleanNombre(nombre);
        if (n == null) throw new IllegalArgumentException("Nombre de área específica requerido");
        return repo.actualizarEspecifica(espId, n);
    }

    @Override
    public void eliminarEspecifica(Integer espId) {
        if (espId == null) throw new IllegalArgumentException("espId requerido");
        repo.eliminarEspecifica(espId);
    }
}
