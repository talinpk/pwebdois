package br.edu.colegiado.web;

import br.edu.colegiado.domain.Curso;
import br.edu.colegiado.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cursos", service.listarTodos());
        return "admin/curso-list";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("curso", new Curso());
        return "admin/curso-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Curso curso = service.buscarPorId(id);
        if (curso == null) return "redirect:/admin/cursos";
        model.addAttribute("curso", curso);
        return "admin/curso-form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("curso") Curso curso, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/curso-form";
        }
        service.salvar(curso);
        redirect.addFlashAttribute("mensagemSucesso", "Curso salvo com sucesso.");
        return "redirect:/admin/cursos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("mensagemSucesso", "Curso excluído.");
        return "redirect:/admin/cursos";
    }
}
