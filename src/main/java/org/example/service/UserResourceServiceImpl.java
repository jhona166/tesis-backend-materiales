package org.example.service;

import org.example.repository.IUserResourceRepository;
import org.example.repository.modelo.UserResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserResourceServiceImpl implements IUserResourceService {
    private final IUserResourceRepository userResourceRepository;

    @Autowired
    public UserResourceServiceImpl(IUserResourceRepository userResourceRepository) {
        this.userResourceRepository = userResourceRepository;
    }

    @Override
    public void crear(UserResource userResource) {
        userResourceRepository.insertar(userResource);
    }

    @Override
    public void actualizar(UserResource userResource) {
        userResourceRepository.actualizar(userResource);
    }

    @Override
    public void eliminar(Integer id) {
        userResourceRepository.eliminar(id);
    }

    @Override
    public UserResource buscarPorId(Integer id) {
        return userResourceRepository.buscarPorId(id);
    }

    @Override
    public List<UserResource> buscarPorUsuarioId(Integer usuarioId) {
        return userResourceRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public Page<UserResource> buscarPorUsuarioId(Integer usuarioId, Pageable pageable) {
        return userResourceRepository.findByUsuarioId(usuarioId, pageable);
    }

    @Override
    public long contarPorUsuarioId(Integer usuarioId) {
        return userResourceRepository.countByUsuarioId(usuarioId);
    }

    @Override
    public List<UserResource> buscarPorUsuarioIdYTipo(Integer usuarioId, String tipo) {
        return userResourceRepository.findByUsuarioIdAndTipo(usuarioId, tipo);
    }

    @Override
    public Page<UserResource> buscarPorUsuarioIdYTipo(Integer usuarioId, String tipo, Pageable pageable) {
        return userResourceRepository.findByUsuarioIdAndTipo(usuarioId, tipo, pageable);
    }

    @Override
    public long contarPorUsuarioIdYTipo(Integer usuarioId, String tipo) {
        return userResourceRepository.countByUsuarioIdAndTipo(usuarioId, tipo);
    }

    @Override
    public List<UserResource> buscarPorUsuarioIdYTipoYSemestre(Integer usuarioId, String tipo, String semestreId) {
        return userResourceRepository.findByUsuarioIdAndTipoAndSemestreId(usuarioId, tipo, semestreId);
    }

    @Override
    public List<UserResource> buscarPorUsuarioIdYTipoYSemestreYMateria(
            Integer usuarioId, String tipo, String semestreId, Integer materiaId
    ) {
        return userResourceRepository.findByUsuarioIdAndTipoAndSemestreIdAndMateriaId(
                usuarioId, tipo, semestreId, materiaId
        );
    }

    @Override
    public Page<UserResource> buscarPorUsuarioIdYTipoYSemestre(
            Integer usuarioId, String tipo, String semestreId, Pageable pageable
    ) {
        return userResourceRepository.findByUsuarioIdAndTipoAndSemestreId(usuarioId, tipo, semestreId, pageable);
    }

    @Override
    public Optional<UserResource> buscarDuplicado(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        return userResourceRepository.findByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
                usuarioId, recursoId, semestreId, materiaId, tipo
        );
    }

    @Override
    public boolean existe(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        return userResourceRepository.existsByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
                usuarioId, recursoId, semestreId, materiaId, tipo
        );
    }

    @Override
    public void eliminarPorUsuarioRecursoSemestreMateriaTipo(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        userResourceRepository.deleteByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
                usuarioId, recursoId, semestreId, materiaId, tipo
        );
    }

    @Override
    public void eliminarPorUsuarioYTipo(Integer usuarioId, String tipo) {
        userResourceRepository.deleteByUsuarioIdAndTipo(usuarioId, tipo);
    }
}
