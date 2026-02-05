package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Assunto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssuntoRepository extends JpaRepository<Assunto, Long> {
}
