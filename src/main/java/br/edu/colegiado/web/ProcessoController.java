package br.edu.colegiado.web;

import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.enums.StatusProcesso;
import br.edu.colegiado.exception.OperacaoNaoPermitidaException;
import br.edu.colegiado.repository.ProcessoSpecification;
import br.edu.colegiado.service.AssuntoService;
import br.edu.colegiado.service.ProcessoService;
import br.edu.colegiado.security.UsuarioPrincipal;
import br.edu.colegiado.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

/**
 * Processos: cadastro pelo aluno (REQFUNC 1, 16) e listagem/distribuição pelo coordenador (REQFUNC 8).
 * Paginação real com Pageable (REQNAOFUNC 9).
 */
@Controller
@RequestMapping("/processos")
public class ProcessoController {

    private final ProcessoService processoService;
    private final AssuntoService assuntoService;
    private final ProfessorService professorService;

    public ProcessoController(ProcessoService processoService, AssuntoService assuntoService,
                               ProfessorService professorService) {
        this.processoService = processoService;
        this.assuntoService = assuntoService;
        this.professorService = professorService;
    }

    /** Listagem com paginação e filtros (REQFUNC 2 e 7): aluno (status, assunto), coordenador (aluno, relator). */
    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(required = false) Long alunoId,
                         @RequestParam(required = false) Long assuntoId,
                         @RequestParam(required = false) StatusProcesso status,
                         @RequestParam(required = false) Long relatorId,
                         @AuthenticationPrincipal UsuarioPrincipal usuario,
                         Model model) {
        Specification<Processo> spec = ProcessoSpecification.comFiltros(alunoId, assuntoId, status, relatorId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("dataCriacao").descending());
        model.addAttribute("page", processoService.listarComFiltros(spec, pageable));
        model.addAttribute("assuntos", assuntoService.listarTodos());
        model.addAttribute("professores", professorService.listarTodos());
        model.addAttribute("filtroAlunoId", alunoId);
        model.addAttribute("filtroAssuntoId", assuntoId);
        model.addAttribute("filtroStatus", status);
        model.addAttribute("filtroRelatorId", relatorId);
        return "processo/processo-list";
    }

    /** Formulário novo processo (aluno) - REQFUNC 1 */
    @GetMapping("/novo")
    public String novo(@RequestParam(value = "alunoId", required = false) Long alunoId,
                       @AuthenticationPrincipal UsuarioPrincipal usuario, Model model) {
        model.addAttribute("processo", new Processo());
        model.addAttribute("assuntos", assuntoService.listarTodos());
        Long effectiveAlunoId = alunoId != null ? alunoId : (usuario != null && usuario.isAluno() ? usuario.getEntityId() : 1L);
        model.addAttribute("alunoId", effectiveAlunoId);
        return "processo/processo-form";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("processo") Processo processo, BindingResult result,
                         @RequestParam(value = "pdf", required = false) MultipartFile pdf,
                         @RequestParam(value = "alunoId", required = false) Long alunoId,
                         @RequestParam(value = "assuntoId", required = false) Long assuntoId,
                         Model model, RedirectAttributes redirect) {
        if (alunoId == null) {
            alunoId = 1L;
        }
        if (assuntoId == null) {
            result.rejectValue("assunto", "NotNull", "Selecione um assunto.");
        } else {
            processo.setAssunto(assuntoService.buscarPorId(assuntoId));
        }
        if (result.hasErrors()) {
            model.addAttribute("assuntos", assuntoService.listarTodos());
            model.addAttribute("alunoId", alunoId);
            return "processo/processo-form";
        }
        var aluno = new br.edu.colegiado.domain.Aluno();
        aluno.setId(alunoId);
        processo.setAluno(aluno);
        try {
            processoService.salvar(processo, pdf);
        } catch (IOException e) {
            model.addAttribute("assuntos", assuntoService.listarTodos());
            model.addAttribute("erroUpload", "Falha ao enviar PDF.");
            return "processo/processo-form";
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
            return "redirect:/processos/novo";
        }
        redirect.addFlashAttribute("mensagemSucesso", "Processo cadastrado com sucesso.");
        return "redirect:/processos";
    }

    /** Tela de distribuir processo a um relator (REQFUNC 8) */
    @GetMapping("/distribuir/{id}")
    public String distribuir(@PathVariable Long id, Model model) {
        Processo processo = processoService.buscarPorIdComAssociacoes(id);
        if (processo == null) return "redirect:/processos";
        model.addAttribute("processo", processo);
        model.addAttribute("professores", professorService.listarTodos());
        return "processo/processo-distribuir";
    }

    @PostMapping("/distribuir")
    public String distribuirPost(@RequestParam("processoId") Long processoId,
                                 @RequestParam("relatorId") Long relatorId,
                                 RedirectAttributes redirect) {
        try {
            processoService.distribuir(processoId, relatorId, professorService);
            redirect.addFlashAttribute("mensagemSucesso", "Processo distribuído ao relator.");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/processos";
    }

    /** Formulário para definir decisão e parecer do relator (REQFUNC 11). */
    @GetMapping("/{id}/parecer")
    public String parecer(@PathVariable Long id, Model model) {
        Processo processo = processoService.buscarPorIdComAssociacoes(id);
        if (processo == null) return "redirect:/processos";
        model.addAttribute("processo", processo);
        return "processo/processo-parecer";
    }

    @PostMapping("/parecer")
    public String salvarParecer(@RequestParam("processoId") Long processoId,
                                @RequestParam(value = "decisaoRelator", required = false) Boolean decisaoRelator,
                                @RequestParam(value = "parecer", required = false) String parecer,
                                RedirectAttributes redirect) {
        try {
            processoService.atualizarParecerRelator(processoId, decisaoRelator, parecer);
            redirect.addFlashAttribute("mensagemSucesso", "Parecer do relator atualizado.");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/processos";
    }
}
