package org.example.service;

import org.example.dto.ClickRequest;
import org.example.dto.HistoryItemDto;
import org.example.dto.HistoryPageDto;
import org.example.repository.IHistoryRepository;
import org.example.repository.IResourcesRepository;
import org.example.repository.modelo.History;
import org.example.repository.modelo.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HistoryServiceImpl implements IHistoryService {

    private final IHistoryRepository historyRepository;
    private final IResourcesRepository resourcesRepository;

    public HistoryServiceImpl(IHistoryRepository historyRepository,
                              IResourcesRepository resourcesRepository) {
        this.historyRepository = historyRepository;
        this.resourcesRepository = resourcesRepository;
    }

    @Override
    public void registrarClick(ClickRequest request) {

        History h = new History();
        h.setUsuarioId(request.getUsuarioId());
        h.setQuery(request.getQuery());

        Integer reward = request.getRelevancia() != null ? request.getRelevancia() : 1;

        if ("OPENALEX".equalsIgnoreCase(request.getFuente())) {

            h.setExternalSource("OPENALEX");
            h.setExternalTitle(request.getTitulo());
            h.setExternalUrl(request.getUrl());
            h.setYear(request.getYear());

            //  contar cuántas veces ya abrió este mismo URL
            Long veces = historyRepository.contarPorUsuarioYUrl(
                    request.getUsuarioId(),
                    request.getUrl()
            );

            if (veces != null && veces >= 1) reward = 4;
            if (veces != null && veces >= 3) reward = 5;

        } else {

            h.setRecursoId(request.getRecursoId());

            Long veces = historyRepository.contarPorUsuarioYRecurso(
                    request.getUsuarioId(),
                    request.getRecursoId()
            );

            if (veces != null && veces >= 1) reward = 4;
            if (veces != null && veces >= 3) reward = 5;
        }

        h.setRelevancia(reward);
        historyRepository.insertar(h);
    }

    @Override
    public HistoryPageDto listarPorUsuario(Integer usuarioId, Integer page, Integer size) {

        int safePage = page == null ? 0 : Math.max(page, 0);
        int safeSize = size == null ? 20 : Math.min(Math.max(size, 1), 50);
        int offset = safePage * safeSize;

        List<History> historyList =
                historyRepository.buscarPorUsuarioPaginado(usuarioId, offset, safeSize);

        Long total = historyRepository.contarPorUsuario(usuarioId);

        List<HistoryItemDto> items = new ArrayList<>();

        for (History h : historyList) {

            HistoryItemDto dto = new HistoryItemDto();
            dto.setFecha(h.getClickedAt()); //  clickedAt

            if (h.getRecursoId() != null) {
                // INTERNO
                Resource r = resourcesRepository.buscarPorId(h.getRecursoId());

                if (r != null) {
                    dto.setTitulo(r.getTitulo());
                    dto.setTipo(r.getTipo());
                    dto.setNivel(r.getNivel());
                    dto.setAnio(r.getAnio());

                    //  camelCase
                    String url = r.getUrlArchivo();
                    dto.setUrl((url == null || url.isBlank()) ? "Sin archivo" : url);

                    dto.setFuente("INTERNO");
                } else {
                    // fallback si eliminaron el recurso
                    dto.setTitulo("(Recurso eliminado)");
                    dto.setFuente("INTERNO");
                    dto.setUrl("Sin archivo");
                }

            } else {
                // OPENALEX
                dto.setTitulo(h.getExternalTitle());
                dto.setAnio(h.getYear());
                dto.setUrl(h.getExternalUrl());
                dto.setFuente("OPENALEX");
            }

            items.add(dto);
        }

        return new HistoryPageDto(items, total, safePage, safeSize);
    }
}