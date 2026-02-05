package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.enums.StatusProcesso;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtros dinâmicos para processos (REQFUNC 2 e 7):
 * - Aluno: filtrar por status ou assunto, ordenar por data de criação.
 * - Coordenador: filtrar por aluno ou professor relator.
 */
public final class ProcessoSpecification {

    private ProcessoSpecification() {
    }

    public static Specification<Processo> comFiltros(Long alunoId, Long assuntoId, StatusProcesso status, Long relatorId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (alunoId != null) {
                predicates.add(cb.equal(root.get("aluno").get("id"), alunoId));
            }
            if (assuntoId != null) {
                predicates.add(cb.equal(root.get("assunto").get("id"), assuntoId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (relatorId != null) {
                predicates.add(cb.equal(root.get("relator").get("id"), relatorId));
            }
            if (predicates.isEmpty()) {
                return null; // sem filtro
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
