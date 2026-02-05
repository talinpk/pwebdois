package br.edu.colegiado.service;

import br.edu.colegiado.domain.Curso;
import br.edu.colegiado.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository repository;

    public CursoService(CursoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Curso> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Curso buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Curso salvar(Curso curso) {
        return repository.save(curso);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
