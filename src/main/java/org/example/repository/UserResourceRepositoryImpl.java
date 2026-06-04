package org.example.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.example.repository.modelo.UserResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UserResourceRepositoryImpl implements IUserResourceRepository {

    @PersistenceContext
    private EntityManager em;
    @Override
    public void insertar(UserResource userResource) {
        em.persist(userResource);
    }

    @Override
    public void actualizar(UserResource userResource) {
        em.merge(userResource);
    }

    @Override
    public void eliminar(Integer id) {
        UserResource ur = em.find(UserResource.class, id);
        if (ur != null) em.remove(ur);
    }
    @Override
    public UserResource buscarPorId(Integer id) {
        return em.find(UserResource.class, id);
    }
    @Override
    public List<UserResource> findByUsuarioId(Integer usuarioId) {
        return em.createQuery(
                        "SELECT ur FROM UserResource ur WHERE ur.usuarioId = :usuarioId ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }
    @Override
    public Page<UserResource> findByUsuarioId(Integer usuarioId, Pageable pageable) {
        List<UserResource> items = em.createQuery(
                        "SELECT ur FROM UserResource ur WHERE ur.usuarioId = :usuarioId ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        long total = countByUsuarioId(usuarioId);
        return new PageImpl<>(items, pageable, total);
    }
    @Override
    public long countByUsuarioId(Integer usuarioId) {
        return em.createQuery(
                        "SELECT COUNT(ur) FROM UserResource ur WHERE ur.usuarioId = :usuarioId",
                        Long.class
                )
                .setParameter("usuarioId", usuarioId)
                .getSingleResult();
    }
    @Override
    public List<UserResource> findByUsuarioIdAndTipo(Integer usuarioId, String tipo) {
        return em.createQuery(
                        "SELECT ur FROM UserResource ur WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .getResultList();
    }

    @Override
    public Page<UserResource> findByUsuarioIdAndTipo(Integer usuarioId, String tipo, Pageable pageable) {
        List<UserResource> items = em.createQuery(
                        "SELECT ur FROM UserResource ur WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        long total = countByUsuarioIdAndTipo(usuarioId, tipo);
        return new PageImpl<>(items, pageable, total);
    }

    @Override
    public long countByUsuarioIdAndTipo(Integer usuarioId, String tipo) {
        return em.createQuery(
                        "SELECT COUNT(ur) FROM UserResource ur WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo)",
                        Long.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .getSingleResult();
    }

    @Override
    public List<UserResource> findByUsuarioIdAndTipoAndSemestreId(Integer usuarioId, String tipo, String semestreId) {
        return em.createQuery(
                        "SELECT ur FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) AND ur.semestreId = :semestreId " +
                                "ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .setParameter("semestreId", semestreId)
                .getResultList();
    }

    @Override
    public List<UserResource> findByUsuarioIdAndTipoAndSemestreIdAndMateriaId(
            Integer usuarioId, String tipo, String semestreId, Integer materiaId
    ) {
        return em.createQuery(
                        "SELECT ur FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) AND ur.semestreId = :semestreId AND ur.materiaId = :materiaId " +
                                "ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .setParameter("semestreId", semestreId)
                .setParameter("materiaId", materiaId)
                .getResultList();
    }

    @Override
    public Page<UserResource> findByUsuarioIdAndTipoAndSemestreId(Integer usuarioId, String tipo, String semestreId, Pageable pageable) {
        List<UserResource> items = em.createQuery(
                        "SELECT ur FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) AND ur.semestreId = :semestreId " +
                                "ORDER BY ur.createdAt DESC",
                        UserResource.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .setParameter("semestreId", semestreId)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        long total = em.createQuery(
                        "SELECT COUNT(ur) FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo) AND ur.semestreId = :semestreId",
                        Long.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .setParameter("semestreId", semestreId)
                .getSingleResult();

        return new PageImpl<>(items, pageable, total);
    }
    @Override
    public Optional<UserResource> findByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        try {
            TypedQuery<UserResource> q = em.createQuery(
                    "SELECT ur FROM UserResource ur " +
                            "WHERE ur.usuarioId = :usuarioId AND ur.recursoId = :recursoId " +
                            "AND ur.semestreId = :semestreId AND ur.materiaId = :materiaId " +
                            "AND UPPER(ur.tipo) = UPPER(:tipo)",
                    UserResource.class
            );

            UserResource r = q.setParameter("usuarioId", usuarioId)
                    .setParameter("recursoId", recursoId)
                    .setParameter("semestreId", semestreId)
                    .setParameter("materiaId", materiaId)
                    .setParameter("tipo", tipo)
                    .getSingleResult();

            return Optional.ofNullable(r);
        } catch (NoResultException ex) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        Long c = em.createQuery(
                        "SELECT COUNT(ur) FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND ur.recursoId = :recursoId " +
                                "AND ur.semestreId = :semestreId AND ur.materiaId = :materiaId " +
                                "AND UPPER(ur.tipo) = UPPER(:tipo)",
                        Long.class
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("recursoId", recursoId)
                .setParameter("semestreId", semestreId)
                .setParameter("materiaId", materiaId)
                .setParameter("tipo", tipo)
                .getSingleResult();

        return c != null && c > 0;
    }

    @Override
    public void deleteByUsuarioIdAndRecursoIdAndSemestreIdAndMateriaIdAndTipo(
            Integer usuarioId, Integer recursoId, String semestreId, Integer materiaId, String tipo
    ) {
        em.createQuery(
                        "DELETE FROM UserResource ur " +
                                "WHERE ur.usuarioId = :usuarioId AND ur.recursoId = :recursoId " +
                                "AND ur.semestreId = :semestreId AND ur.materiaId = :materiaId " +
                                "AND UPPER(ur.tipo) = UPPER(:tipo)"
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("recursoId", recursoId)
                .setParameter("semestreId", semestreId)
                .setParameter("materiaId", materiaId)
                .setParameter("tipo", tipo)
                .executeUpdate();
    }

    @Override
    public void deleteByUsuarioIdAndTipo(Integer usuarioId, String tipo) {
        em.createQuery(
                        "DELETE FROM UserResource ur WHERE ur.usuarioId = :usuarioId AND UPPER(ur.tipo) = UPPER(:tipo)"
                )
                .setParameter("usuarioId", usuarioId)
                .setParameter("tipo", tipo)
                .executeUpdate();
    }


    @Override
    public void deleteByUsuarioId(Integer usuarioId) {
        em.createQuery(
                        "DELETE FROM UserResource ur WHERE ur.usuarioId = :usuarioId"
                )
                .setParameter("usuarioId", usuarioId)
                .executeUpdate();
    }
}
