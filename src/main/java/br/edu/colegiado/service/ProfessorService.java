package br.edu.colegiado.service;

import br.edu.colegiado.domain.Professor;
import br.edu.colegiado.domain.enums.Perfil;
import br.edu.colegiado.repository.ProfessorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Professor> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Professor> listarCoordenadores() {
        return repository.findByCoordenadorTrueAndAtivoTrue();
    }

    @Transactional(readOnly = true)
    public Professor buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Professor salvar(Professor professor) {
        if (professor.getSenhaHash() != null && !professor.getSenhaHash().isBlank() && !professor.getSenhaHash().startsWith("$2a$")) {
            professor.setSenhaHash(passwordEncoder.encode(professor.getSenhaHash()));
        } else if (professor.getId() != null) {
            repository.findById(professor.getId()).ifPresent(existing -> professor.setSenhaHash(existing.getSenhaHash()));
        }
        if (professor.isCoordenador()) {
            professor.setPerfil(Perfil.ROLE_COORDENADOR);
        } else {
            professor.setPerfil(Perfil.ROLE_PROFESSOR);
        }
        return repository.save(professor);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
