package br.edu.colegiado.repository;

import br.edu.colegiado.domain.Professor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    Optional<Professor> findByEmail(String email);

    List<Professor> findByCoordenadorTrueAndAtivoTrue();

    List<Professor> findByAtivoTrue();

    boolean existsByEmail(String email);
}
