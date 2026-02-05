package br.edu.colegiado.service;

import br.edu.colegiado.domain.Assunto;
import br.edu.colegiado.repository.AssuntoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssuntoService {

    private final AssuntoRepository repository;

    public AssuntoService(AssuntoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Assunto> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Assunto buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Assunto salvar(Assunto assunto) {
        return repository.save(assunto);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
