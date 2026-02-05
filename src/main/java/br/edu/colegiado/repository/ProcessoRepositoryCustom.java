package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Processo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

public interface ProcessoRepositoryCustom {

    /**
     * Lista processos com associações aluno, assunto e relator carregadas (evita LazyInitializationException
     * quando open-in-view está desabilitado).
     */
    Page<Processo> findAllWithAssociations(Specification<Processo> spec, Pageable pageable);
}
