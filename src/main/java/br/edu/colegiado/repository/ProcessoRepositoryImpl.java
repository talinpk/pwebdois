package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Processo;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProcessoRepositoryImpl implements ProcessoRepositoryCustom {

    private final EntityManager em;

    public ProcessoRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Page<Processo> findAllWithAssociations(Specification<Processo> spec, Pageable pageable) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Processo.class);
        var root = cq.from(Processo.class);

        if (spec != null) {
            var predicate = spec.toPredicate(root, cq, cb);
            if (predicate != null) {
                cq.where(predicate);
            }
        }
        cq.orderBy(cb.desc(root.get("dataCriacao")));

        TypedQuery<Processo> query = em.createQuery(cq);
        @SuppressWarnings("unchecked")
        EntityGraph<Processo> graph = (EntityGraph<Processo>) em.getEntityGraph("Processo.listagem");
        query.setHint("jakarta.persistence.fetchgraph", graph);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Processo> content = query.getResultList();

        long total = countWithSpec(spec);
        return new PageImpl<>(content, pageable, total);
    }

    private long countWithSpec(Specification<Processo> spec) {
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(Long.class);
        var root = cq.from(Processo.class);
        cq.select(cb.count(root));
        if (spec != null) {
            var predicate = spec.toPredicate(root, cq, cb);
            if (predicate != null) {
                cq.where(predicate);
            }
        }
        return em.createQuery(cq).getSingleResult();
    }
}
