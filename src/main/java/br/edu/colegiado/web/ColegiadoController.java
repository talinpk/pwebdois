package br.edu.colegiado.web;

import br.edu.colegiado.domain.Colegiado;
import br.edu.colegiado.service.ColegiadoService;
import br.edu.colegiado.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/colegiados")
public class ColegiadoController {

    private final ColegiadoService service;
    private final ProfessorService professorService;

    public ColegiadoController(ColegiadoService service, ProfessorService professorService) {
        this.service = service;
        this.professorService = professorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("colegiados", service.listarTodos());
        return "admin/colegiado-list";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("colegiado", new Colegiado());
        model.addAttribute("professores", professorService.listarTodos());
        return "admin/colegiado-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Colegiado colegiado = service.buscarPorId(id);
        if (colegiado == null) return "redirect:/admin/colegiados";
        model.addAttribute("colegiado", colegiado);
        model.addAttribute("professores", professorService.listarTodos());
        return "admin/colegiado-form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("colegiado") Colegiado colegiado, BindingResult result,
                         @RequestParam(value = "membroIds", required = false) long[] membroIds,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("professores", professorService.listarTodos());
            return "admin/colegiado-form";
        }
        if (membroIds != null) {
            colegiado.getMembros().clear();
            for (long mid : membroIds) {
                var p = professorService.buscarPorId(mid);
                if (p != null) colegiado.getMembros().add(p);
            }
        }
        service.salvar(colegiado);
        redirect.addFlashAttribute("mensagemSucesso", "Colegiado salvo com sucesso.");
        return "redirect:/admin/colegiados";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("mensagemSucesso", "Colegiado excluído.");
        return "redirect:/admin/colegiados";
    }
}
