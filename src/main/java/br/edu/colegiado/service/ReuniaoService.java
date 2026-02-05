package br.edu.colegiado.service;

import br.edu.colegiado.domain.*;
import br.edu.colegiado.domain.enums.StatusProcesso;
import br.edu.colegiado.domain.enums.StatusReuniao;
import br.edu.colegiado.exception.OperacaoNaoPermitidaException;
import br.edu.colegiado.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gestão de reuniões (REQFUNC 9), apregoamento e votação (REQFUNC 11), encerramento (REQFUNC 12).
 * Sessão única ativa (REQFUNC 10). Imutabilidade após encerramento (REQFUNC 12).
 */
@Service
public class ReuniaoService {

    private final ReuniaoRepository reuniaoRepository;
    private final ProcessoRepository processoRepository;
    private final VotoRepository votoRepository;

    public ReuniaoService(ReuniaoRepository reuniaoRepository, ProcessoRepository processoRepository,
                          VotoRepository votoRepository) {
        this.reuniaoRepository = reuniaoRepository;
        this.processoRepository = processoRepository;
        this.votoRepository = votoRepository;
    }

    @Transactional(readOnly = true)
    public List<Reuniao> listarAbertas() {
        return reuniaoRepository.findByEncerradaFalseOrderByDataHoraAsc();
    }

    @Transactional(readOnly = true)
    public Reuniao buscarPorId(Long id) {
        return reuniaoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean existeSessaoEmAndamento() {
        return reuniaoRepository.existsByStatusReuniao(StatusReuniao.EM_ANDAMENTO);
    }

    @Transactional
    public Reuniao criar(Reuniao reuniao) {
        reuniao.setStatusReuniao(StatusReuniao.AGENDADA);
        return reuniaoRepository.save(reuniao);
    }

    /**
     * Inicia a sessão da reunião (REQFUNC 10). Apenas uma sessão pode estar EM_ANDAMENTO por vez.
     */
    @Transactional
    public void iniciarSessao(Long reuniaoId) {
        if (reuniaoRepository.existsByStatusReuniao(StatusReuniao.EM_ANDAMENTO)) {
            throw new OperacaoNaoPermitidaException("Já existe uma sessão em andamento. Apenas uma sessão pode estar ativa por vez (REQFUNC 10).");
        }
        Reuniao r = reuniaoRepository.findById(reuniaoId).orElseThrow();
        if (r.isEncerrada()) {
            throw new OperacaoNaoPermitidaException("Não é possível iniciar uma reunião já encerrada.");
        }
        r.setStatusReuniao(StatusReuniao.EM_ANDAMENTO);
        reuniaoRepository.save(r);
    }

    /** Define a pauta (processos a serem julgados) e participantes (REQFUNC 9). Só permitido se sessão EM_ANDAMENTO e não encerrada. */
    @Transactional
    public void definirPauta(Long reuniaoId, List<Long> processoIds, List<Long> participanteIds,
                            ProfessorService professorService) {
        Reuniao r = reuniaoRepository.findById(reuniaoId).orElseThrow();
        validarReuniaoEditavel(r);
        for (PautaReuniao item : new ArrayList<>(r.getPauta())) {
            Processo p = item.getProcesso();
            p.setStatus(StatusProcesso.DISTRIBUIDO);
            p.setReuniao(null);
            processoRepository.save(p);
        }
        r.getPauta().clear();
        r.getParticipantes().clear();
        int ordem = 0;
        for (Long pid : processoIds) {
            Processo p = processoRepository.findById(pid).orElse(null);
            if (p != null && p.getStatus() == StatusProcesso.DISTRIBUIDO) {
                validarProcessoEditavel(p);
                PautaReuniao item = new PautaReuniao();
                item.setReuniao(r);
                item.setProcesso(p);
                item.setOrdemPauta(ordem++);
                r.getPauta().add(item);
                p.setStatus(StatusProcesso.EM_PAUTA);
                p.setReuniao(r);
                processoRepository.save(p);
            }
        }
        for (Long profId : participanteIds) {
            Professor prof = professorService.buscarPorId(profId);
            if (prof != null) {
                ParticipanteReuniao part = new ParticipanteReuniao();
                part.setReuniao(r);
                part.setProfessor(prof);
                r.getParticipantes().add(part);
            }
        }
        reuniaoRepository.save(r);
    }

    /** Registra o voto de um professor em um processo (REQFUNC 11). Com justificativa (REQFUNC 5). Imutabilidade (REQFUNC 12). */
    @Transactional
    public void registrarVoto(Long reuniaoId, Long processoId, Long professorId, boolean favoravel, String justificativa,
                             ProfessorService professorService) {
        Reuniao r = reuniaoRepository.findById(reuniaoId).orElseThrow();
        validarReuniaoEditavel(r);
        Processo p = processoRepository.findById(processoId).orElseThrow();
        validarProcessoEditavel(p);
        Professor prof = professorService.buscarPorId(professorId);
        if (prof == null) return;
        Voto v = votoRepository.findByReuniaoIdAndProcessoIdAndProfessorId(reuniaoId, processoId, professorId)
                .orElse(new Voto());
        v.setReuniao(r);
        v.setProcesso(p);
        v.setProfessor(prof);
        v.setFavoravel(favoravel);
        v.setJustificativa(justificativa);
        votoRepository.save(v);
    }

    /**
     * Calcula o resultado com base no voto do relator (REQFUNC 11):
     * - Se a maioria seguir o relator, prevalece a decisão dele.
     * - Se a maioria divergir do relator, o resultado é o contrário da decisão do relator.
     * Usa Processo.decisaoRelator como decisão oficial do relator.
     */
    public boolean calcularResultado(Processo processo, Reuniao reuniao) {
        Boolean decisaoRelator = processo.getDecisaoRelator();
        if (decisaoRelator == null) {
            decisaoRelator = Boolean.TRUE; // fallback se não informado
        }
        List<Voto> votos = votoRepository.findByReuniaoIdAndProcessoId(reuniao.getId(), processo.getId());
        long favoraveis = votos.stream().filter(Voto::isFavoravel).count();
        long desfavoraveis = votos.size() - favoraveis;
        boolean resultadoMaioria = favoraveis > desfavoraveis;
        if (resultadoMaioria == decisaoRelator) {
            return decisaoRelator; // maioria segue o relator: prevalece a decisão do relator
        }
        return !decisaoRelator; // maioria diverge: resultado é o contrário da decisão do relator
    }

    /** Encerra a reunião e trava os resultados nos processos (REQFUNC 12). */
    @Transactional
    public void encerrar(Long reuniaoId) {
        Reuniao r = reuniaoRepository.findById(reuniaoId).orElseThrow();
        if (r.isEncerrada()) {
            throw new OperacaoNaoPermitidaException("Reunião já está encerrada.");
        }
        r.setEncerrada(true);
        r.setStatusReuniao(StatusReuniao.ENCERRADA);
        r.setDataEncerramento(LocalDateTime.now());
        List<PautaReuniao> pautaOrdenada = r.getPauta().stream()
                .sorted(Comparator.comparingInt(PautaReuniao::getOrdemPauta))
                .collect(Collectors.toList());
        for (PautaReuniao item : pautaOrdenada) {
            Processo p = item.getProcesso();
            p.setResultadoFavoravel(calcularResultado(p, r));
            p.setStatus(StatusProcesso.JULGADO);
            processoRepository.save(p);
        }
        reuniaoRepository.save(r);
    }

    private void validarReuniaoEditavel(Reuniao r) {
        if (r.isEncerrada()) {
            throw new OperacaoNaoPermitidaException("Não é possível alterar uma reunião já encerrada (REQFUNC 12).");
        }
        if (r.getStatusReuniao() != StatusReuniao.EM_ANDAMENTO) {
            throw new OperacaoNaoPermitidaException("A reunião precisa estar em andamento para esta operação. Inicie a sessão primeiro.");
        }
    }

    private void validarProcessoEditavel(Processo p) {
        if (p.getStatus() == StatusProcesso.JULGADO) {
            throw new OperacaoNaoPermitidaException("Não é possível alterar um processo já julgado (REQFUNC 12).");
        }
    }
}
