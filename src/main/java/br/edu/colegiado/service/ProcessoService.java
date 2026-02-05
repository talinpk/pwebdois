package br.edu.colegiado.service;

import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.enums.StatusProcesso;
import br.edu.colegiado.exception.OperacaoNaoPermitidaException;
import br.edu.colegiado.repository.ProcessoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProcessoService {

    private final ProcessoRepository repository;
    private final ArquivoStorageService arquivoStorageService;

    public ProcessoService(ProcessoRepository repository, ArquivoStorageService arquivoStorageService) {
        this.repository = repository;
        this.arquivoStorageService = arquivoStorageService;
    }

    @Transactional(readOnly = true)
    public Page<Processo> listarTodos(Pageable pageable) {
        return repository.findAllByOrderByDataCriacaoDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Processo> listarComFiltros(Specification<Processo> spec, Pageable pageable) {
        return repository.findAllWithAssociations(spec, pageable);
    }

    @Transactional(readOnly = true)
    public List<Processo> listarPorAluno(Long alunoId) {
        return repository.findByAlunoIdOrderByDataCriacaoDesc(alunoId);
    }

    @Transactional(readOnly = true)
    public Processo buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    /** Busca processo com aluno, assunto e relator já carregados (para exibição em telas como distribuir/parecer). */
    @Transactional(readOnly = true)
    public Processo buscarPorIdComAssociacoes(Long id) {
        return repository.findByIdWithAssociations(id).orElse(null);
    }

    /**
     * Cadastro de processo pelo aluno (REQFUNC 1) e upload de PDF (REQFUNC 16).
     * PDF pode ser enviado durante ou após a criação, desde que o processo ainda não tenha sido distribuído.
     */
    @Transactional
    public Processo salvar(Processo processo, MultipartFile pdf) throws IOException {
        validarProcessoEditavel(processo);
        processo = repository.save(processo);
        if (pdf != null && !pdf.isEmpty()) {
            permitirUploadPdf(processo);
            String filename = arquivoStorageService.store(pdf, processo.getId());
            if (filename != null) {
                processo.setPdfPath(filename);
                processo = repository.save(processo);
            }
        }
        return processo;
    }

    /**
     * Upload de PDF em processo existente (REQFUNC 16): permitido durante ou após a criação,
     * desde que o processo ainda não tenha sido distribuído.
     */
    @Transactional
    public Processo anexarPdf(Long processoId, MultipartFile pdf) throws IOException {
        Processo processo = repository.findById(processoId).orElseThrow();
        permitirUploadPdf(processo);
        if (pdf != null && !pdf.isEmpty()) {
            String filename = arquivoStorageService.store(pdf, processo.getId());
            if (filename != null) {
                processo.setPdfPath(filename);
                processo = repository.save(processo);
            }
        }
        return processo;
    }

    private void permitirUploadPdf(Processo processo) {
        if (processo.getStatus() != null && processo.getStatus() != StatusProcesso.CRIADO) {
            throw new OperacaoNaoPermitidaException(
                "Upload de PDF só é permitido enquanto o processo não tiver sido distribuído (REQFUNC 16). Status atual: " + processo.getStatus());
        }
    }

    /** Distribuição a um relator pelo coordenador (REQFUNC 8). Imutabilidade: não distribuir processo já julgado. */
    @Transactional
    public void distribuir(Long processoId, Long relatorId, ProfessorService professorService) {
        Processo p = repository.findById(processoId).orElseThrow();
        validarProcessoEditavel(p);
        p.setRelator(professorService.buscarPorId(relatorId));
        p.setStatus(StatusProcesso.DISTRIBUIDO);
        repository.save(p);
    }

    /** Atualiza decisão e parecer do relator antes do julgamento coletivo (REQFUNC 11). */
    @Transactional
    public void atualizarParecerRelator(Long processoId, Boolean decisaoRelator, String parecer) {
        Processo p = repository.findById(processoId).orElseThrow();
        validarProcessoEditavel(p);
        if (p.getStatus() != StatusProcesso.DISTRIBUIDO && p.getStatus() != StatusProcesso.EM_PAUTA) {
            throw new OperacaoNaoPermitidaException("Parecer do relator só pode ser definido para processo distribuído ou em pauta.");
        }
        p.setDecisaoRelator(decisaoRelator);
        p.setParecer(parecer);
        repository.save(p);
    }

    @Transactional
    public void excluir(Long id) {
        Processo p = repository.findById(id).orElse(null);
        if (p != null) {
            validarProcessoEditavel(p);
            repository.deleteById(id);
        }
    }

    private void validarProcessoEditavel(Processo p) {
        if (p.getId() != null && p.getStatus() == StatusProcesso.JULGADO) {
            throw new OperacaoNaoPermitidaException("Não é possível alterar um processo já julgado (REQFUNC 12).");
        }
    }
}
