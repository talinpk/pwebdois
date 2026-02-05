package br.edu.colegiado.web;

import br.edu.colegiado.domain.Processo;
import br.edu.colegiado.domain.Reuniao;
import br.edu.colegiado.domain.enums.StatusProcesso;
import br.edu.colegiado.exception.OperacaoNaoPermitidaException;
import br.edu.colegiado.service.AtaPdfService;
import br.edu.colegiado.service.ColegiadoService;
import br.edu.colegiado.service.ProcessoService;
import br.edu.colegiado.service.ProfessorService;
import br.edu.colegiado.service.ReuniaoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gestão de reuniões (REQFUNC 9), tela de apregoamento (REQFUNC 11), encerramento (REQFUNC 12).
 */
@Controller
@RequestMapping("/reunioes")
public class ReuniaoController {

    private final ReuniaoService reuniaoService;
    private final ColegiadoService colegiadoService;
    private final ProfessorService professorService;
    private final ProcessoService processoService;
    private final AtaPdfService ataPdfService;

    public ReuniaoController(ReuniaoService reuniaoService, ColegiadoService colegiadoService,
                             ProfessorService professorService, ProcessoService processoService,
                             AtaPdfService ataPdfService) {
        this.reuniaoService = reuniaoService;
        this.colegiadoService = colegiadoService;
        this.professorService = professorService;
        this.processoService = processoService;
        this.ataPdfService = ataPdfService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reunioes", reuniaoService.listarAbertas());
        return "reuniao/reuniao-list";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("reuniao", new Reuniao());
        model.addAttribute("colegiados", colegiadoService.listarTodos());
        model.addAttribute("coordenadores", professorService.listarCoordenadores());
        return "reuniao/reuniao-form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("reuniao") Reuniao reuniao, BindingResult result,
                        @RequestParam("colegiadoId") Long colegiadoId,
                        @RequestParam("coordenadorId") Long coordenadorId,
                        Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("colegiados", colegiadoService.listarTodos());
            model.addAttribute("coordenadores", professorService.listarCoordenadores());
            return "reuniao/reuniao-form";
        }
        reuniao.setColegiado(colegiadoService.buscarPorId(colegiadoId));
        reuniao.setCoordenador(professorService.buscarPorId(coordenadorId));
        reuniaoService.criar(reuniao);
        redirect.addFlashAttribute("mensagemSucesso", "Reunião criada. Inicie a sessão para definir a pauta.");
        return "redirect:/reunioes";
    }

    /** Inicia a sessão da reunião (REQFUNC 10 - apenas uma sessão ativa por vez). */
    @PostMapping("/{id}/iniciar")
    public String iniciarSessao(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            reuniaoService.iniciarSessao(id);
            redirect.addFlashAttribute("mensagemSucesso", "Sessão iniciada.");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/reunioes";
    }

    /** Definir pauta e participantes (REQFUNC 9). Só após iniciar sessão. */
    @GetMapping("/{id}/pauta")
    public String pauta(@PathVariable Long id, Model model) {
        Reuniao r = reuniaoService.buscarPorId(id);
        if (r == null) return "redirect:/reunioes";
        model.addAttribute("reuniao", r);
        List<Processo> distribuidos = processoService.listarTodos(PageRequest.of(0, 500)).getContent()
                .stream().filter(p -> p.getStatus() == StatusProcesso.DISTRIBUIDO).collect(Collectors.toList());
        model.addAttribute("processosDisponiveis", distribuidos);
        model.addAttribute("professores", professorService.listarTodos());
        return "reuniao/reuniao-pauta";
    }

    @PostMapping("/{id}/pauta")
    public String salvarPauta(@PathVariable Long id,
                              @RequestParam(value = "processoIds", required = false) long[] processoIds,
                              @RequestParam(value = "participanteIds", required = false) long[] participanteIds,
                              RedirectAttributes redirect) {
        try {
            List<Long> pIds = processoIds != null ? Arrays.stream(processoIds).boxed().collect(Collectors.toList()) : List.of();
            List<Long> partIds = participanteIds != null ? Arrays.stream(participanteIds).boxed().collect(Collectors.toList()) : List.of();
            reuniaoService.definirPauta(id, pIds, partIds, professorService);
            redirect.addFlashAttribute("mensagemSucesso", "Pauta definida.");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/reunioes/" + id + "/apregoamento";
    }

    /** Tela de condução do apregoamento (REQFUNC 11). */
    @GetMapping("/{id}/apregoamento")
    public String apregoamento(@PathVariable Long id, Model model) {
        Reuniao r = reuniaoService.buscarPorId(id);
        if (r == null) return "redirect:/reunioes";
        model.addAttribute("reuniao", r);
        return "reuniao/apregoamento";
    }

    @PostMapping("/{id}/voto")
    public String registrarVoto(@PathVariable Long id,
                               @RequestParam Long processoId,
                               @RequestParam Long professorId,
                               @RequestParam boolean favoravel,
                               @RequestParam(value = "justificativa", required = false) String justificativa,
                               RedirectAttributes redirect) {
        try {
            reuniaoService.registrarVoto(id, processoId, professorId, favoravel, justificativa, professorService);
            redirect.addFlashAttribute("mensagemSucesso", "Voto registrado.");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/reunioes/" + id + "/apregoamento";
    }

    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            reuniaoService.encerrar(id);
            redirect.addFlashAttribute("mensagemSucesso", "Reunião encerrada. Dados travados (REQFUNC 12).");
        } catch (OperacaoNaoPermitidaException e) {
            redirect.addFlashAttribute("mensagemErro", e.getMessage());
        }
        return "redirect:/reunioes";
    }

    /** Emite PDF da ata da reunião (apenas reuniões encerradas). */
    @GetMapping("/{id}/ata.pdf")
    public ResponseEntity<byte[]> emitirAta(@PathVariable Long id) {
        Reuniao r = reuniaoService.buscarPorId(id);
        if (r == null) {
            return ResponseEntity.notFound().build();
        }
        if (!r.isEncerrada()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            byte[] pdf = ataPdfService.gerarAta(r);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ata-reuniao-" + id + ".pdf");
            return ResponseEntity.ok().headers(headers).body(pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
