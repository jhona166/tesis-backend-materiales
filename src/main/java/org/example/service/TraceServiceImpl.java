package org.example.service;

import org.example.dto.TraceResumenDto;
import org.example.repository.ITraceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TraceServiceImpl implements ITraceService {

    private final ITraceRepository traceRepository;

    public TraceServiceImpl(ITraceRepository traceRepository) {
        this.traceRepository = traceRepository;
    }

    @Override
    public void registrarLogin(Integer usuId) {
        traceRepository.upsertLogin(usuId);
    }

    @Override
    public void registrarActividad(Integer usuId) {
        traceRepository.updateLastSeen(usuId);
    }

    @Override
    public List<TraceResumenDto> resumenEstudiantes(int onlineMinutes) {
        int mins = onlineMinutes <= 0 ? 5 : onlineMinutes;
        LocalDateTime limite = LocalDateTime.now().minusMinutes(mins);

        //  Si tu rol en BD es "ESTUDIANTE", usará eso.
        //  Si tu rol en BD es "USUARIO", hace fallback automático.
        List<TraceResumenDto> list = traceRepository.listarResumenPorRol("ESTUDIANTE");
        if (list == null || list.isEmpty()) {
            list = traceRepository.listarResumenPorRol("USUARIO");
        }

        for (TraceResumenDto dto : list) {
            if (dto.getLastLoginAt() == null && dto.getLastSeenAt() == null) {
                dto.setEstado("SIN_REGISTRO");
            } else if (dto.getLastSeenAt() != null && dto.getLastSeenAt().isAfter(limite)) {
                dto.setEstado("EN_LINEA");
            } else {
                dto.setEstado("INACTIVO");
            }
        }
        return list;
    }
}