package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Reuniao;
import br.edu.colegiado.domain.enums.StatusReuniao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReuniaoRepository extends JpaRepository<Reuniao, Long> {

    List<Reuniao> findByEncerradaFalseOrderByDataHoraAsc();

    List<Reuniao> findByCoordenadorIdOrderByDataHoraDesc(Long coordenadorId);

    /** Para REQFUNC 10: verificar se já existe sessão em andamento. */
    boolean existsByStatusReuniao(StatusReuniao status);
}
