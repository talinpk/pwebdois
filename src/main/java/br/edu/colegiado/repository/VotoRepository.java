package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Voto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VotoRepository extends JpaRepository<Voto, Long> {

    List<Voto> findByReuniaoIdAndProcessoId(Long reuniaoId, Long processoId);

    Optional<Voto> findByReuniaoIdAndProcessoIdAndProfessorId(Long reuniaoId, Long processoId, Long professorId);
}
