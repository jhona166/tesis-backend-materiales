package org.example.service;

import org.example.repository.modelo.UserResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface IUserResourceService {

    void crear(UserResource userResource);

    void actualizar(UserResource userResource);

    void eliminar(Integer id);

    UserResource buscarPorId(Integer id);

    List<UserResource> buscarPorUsuarioId(Integer usuarioId);

    Page<UserResource> buscarPorUsuarioId(Integer usuarioId, Pageable pageable);

    long contarPorUsuarioId(Integer usuarioId);

    List<UserResource> buscarPorUsuarioIdYTipo(Integer usuarioId, String tipo);

    Page<UserResource> buscarPorUsuarioIdYTipo(Integer usuarioId, String tipo, Pageable pageable);

    long contarPorUsuarioIdYTipo(Integer usuarioId, String tipo);

    List<UserResource> buscarPorUsuarioIdYTipoYSemestre(Integer usuarioId, String tipo, String semestreId);

    List<UserResource> buscarPorUsuarioIdYTipoYSemestreYMateria(
            Integer usuarioId, String tipo, String semestreId, Integer materiaId
    );

    Page<UserResource> buscarPorUsuarioIdYTipoYSemestre(
            Integer usuarioId, String tipo, String semestreId, Pageable pageable
    );

    Optional<UserResource> buscarDuplicado(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    );

    boolean existe(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    );

    void eliminarPorUsuarioRecursoSemestreMateriaTipo(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    );

    void eliminarPorUsuarioYTipo(Integer usuarioId, String tipo);


}

