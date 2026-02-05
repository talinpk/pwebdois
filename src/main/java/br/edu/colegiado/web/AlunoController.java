package br.edu.colegiado.web;

import br.edu.colegiado.domain.Aluno;
import br.edu.colegiado.service.AlunoService;
import br.edu.colegiado.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/alunos")
public class AlunoController {

    private final AlunoService service;
    private final CursoService cursoService;

    public AlunoController(AlunoService service, CursoService cursoService) {
        this.service = service;
        this.cursoService = cursoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("alunos", service.listarTodos());
        return "admin/aluno-list";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("aluno", new Aluno());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "admin/aluno-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Aluno aluno = service.buscarPorId(id);
        if (aluno == null) return "redirect:/admin/alunos";
        model.addAttribute("aluno", aluno);
        model.addAttribute("cursos", cursoService.listarTodos());
        return "admin/aluno-form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("aluno") Aluno aluno, BindingResult result,
                        Model model, RedirectAttributes redirect) {
        if (aluno.getId() == null && (aluno.getSenhaHash() == null || aluno.getSenhaHash().isBlank())) {
            result.rejectValue("senhaHash", "NotBlank", "Senha é obrigatória no cadastro.");
        }
        if (result.hasErrors()) {
            model.addAttribute("cursos", cursoService.listarTodos());
            return "admin/aluno-form";
        }
        if (aluno.getCurso() != null && aluno.getCurso().getId() != null) {
            aluno.setCurso(cursoService.buscarPorId(aluno.getCurso().getId()));
        }
        service.salvar(aluno);
        redirect.addFlashAttribute("mensagemSucesso", "Aluno salvo com sucesso.");
        return "redirect:/admin/alunos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("mensagemSucesso", "Aluno excluído.");
        return "redirect:/admin/alunos";
    }
}
