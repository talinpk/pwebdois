package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.enums.StatusProcesso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProcessoRepository extends JpaRepository<Processo, Long>, JpaSpecificationExecutor<Processo>, ProcessoRepositoryCustom {

    Page<Processo> findAllByOrderByDataCriacaoDesc(Pageable pageable);

    List<Processo> findByAlunoIdOrderByDataCriacaoDesc(Long alunoId);

    List<Processo> findByStatus(StatusProcesso status);

    List<Processo> findByRelatorIdAndStatus(Long relatorId, StatusProcesso status);

    /** Busca processo com aluno, assunto e relator carregados (evita LazyInitializationException na view). */
    @Query("SELECT p FROM Processo p LEFT JOIN FETCH p.aluno LEFT JOIN FETCH p.assunto LEFT JOIN FETCH p.relator WHERE p.id = :id")
    Optional<Processo> findByIdWithAssociations(@Param("id") Long id);
}
