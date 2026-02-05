package br.edu.colegiado.security;

import br.edu.colegiado.domain.Aluno;
import br.edu.colegiado.domain.Professor;
import br.edu.colegiado.domain.enums.Perfil;
import br.edu.colegiado.repository.AlunoRepository;
import br.edu.colegiado.repository.ProfessorRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Carrega usuário por e-mail: primeiro tenta Aluno, depois Professor (RBAC).
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;

    public UsuarioDetailsService(AlunoRepository alunoRepository, ProfessorRepository professorRepository) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
    }

    @Override
    public UsuarioPrincipal loadUserByUsername(String username) throws UsernameNotFoundException {
        return alunoRepository.findByEmail(username)
                .map(this::fromAluno)
                .orElseGet(() -> professorRepository.findByEmail(username)
                        .map(this::fromProfessor)
                        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username)));
    }

    private UsuarioPrincipal fromAluno(Aluno a) {
        return new UsuarioPrincipal(a.getEmail(), a.getSenhaHash(),
                List.of(a.getPerfil() != null ? a.getPerfil() : Perfil.ROLE_ALUNO),
                a.getId(), "ALUNO");
    }

    private UsuarioPrincipal fromProfessor(Professor p) {
        List<Perfil> perfis = new java.util.ArrayList<>();
        if (p.isAdmin()) perfis.add(Perfil.ROLE_ADMIN);
        if (p.isCoordenador()) perfis.add(Perfil.ROLE_COORDENADOR);
        if (perfis.isEmpty()) perfis.add(p.getPerfil() != null ? p.getPerfil() : Perfil.ROLE_PROFESSOR);
        return new UsuarioPrincipal(p.getEmail(), p.getSenhaHash(), perfis, p.getId(), "PROFESSOR");
    }
}
