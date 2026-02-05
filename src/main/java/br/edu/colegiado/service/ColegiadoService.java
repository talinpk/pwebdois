package br.edu.colegiado.service;

import br.edu.colegiado.domain.Colegiado;
import br.edu.colegiado.repository.ColegiadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ColegiadoService {

    private final ColegiadoRepository repository;

    public ColegiadoService(ColegiadoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Colegiado> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Colegiado buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Transactional
    public Colegiado salvar(Colegiado colegiado) {
        return repository.save(colegiado);
    }

    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }
}
