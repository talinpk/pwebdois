package br.edu.colegiado.service;

import br.edu.colegiado.domain.Aluno;
import br.edu.colegiado.repository.AlunoRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AlunoService(AlunoRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Aluno> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Aluno buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Aluno salvar(Aluno aluno) {
        if (aluno.getSenhaHash() != null && !aluno.getSenhaHash().isBlank() && !aluno.getSenhaHash().startsWith("$2a$")) {
            aluno.setSenhaHash(passwordEncoder.encode(aluno.getSenhaHash()));
        } else if (aluno.getId() != null) {
            repository.findById(aluno.getId()).ifPresent(existing -> aluno.setSenhaHash(existing.getSenhaHash()));
        }
        return repository.save(aluno);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
