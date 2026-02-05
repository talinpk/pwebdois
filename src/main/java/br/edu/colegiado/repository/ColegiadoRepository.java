package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Colegiado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColegiadoRepository extends JpaRepository<Colegiado, Long> {
}
