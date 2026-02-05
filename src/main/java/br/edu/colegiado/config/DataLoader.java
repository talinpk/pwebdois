package br.edu.colegiado.config;

import br.edu.colegiado.domain.*;
import br.edu.colegiado.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga inicial para desenvolvimento: admin, curso, assunto.
 */
@Component
@Profile("dev")
public class DataLoader implements CommandLineRunner {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final CursoRepository cursoRepository;
    private final AssuntoRepository assuntoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(AlunoRepository alunoRepository, ProfessorRepository professorRepository,
                      CursoRepository cursoRepository, AssuntoRepository assuntoRepository,
                      PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.cursoRepository = cursoRepository;
        this.assuntoRepository = assuntoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (professorRepository.count() > 0) return;
        Curso curso = new Curso();
        curso.setNome("Ciência da Computação");
        curso = cursoRepository.save(curso);
        Assunto assunto = new Assunto();
        assunto.setDescricao("Aproveitamento de disciplina");
        assuntoRepository.save(assunto);
        Professor admin = new Professor();
        admin.setNome("Administrador");
        admin.setEmail("admin@colegiado.edu.br");
        admin.setSenhaHash(passwordEncoder.encode("admin123"));
        admin.setCoordenador(true);
        admin.setAdmin(true);
        admin.setAtivo(true);
        professorRepository.save(admin);
        Aluno aluno = new Aluno();
        aluno.setNome("Aluno Teste");
        aluno.setEmail("aluno@colegiado.edu.br");
        aluno.setMatricula("12345");
        aluno.setSenhaHash(passwordEncoder.encode("aluno123"));
        aluno.setCurso(curso);
        aluno.setAtivo(true);
        alunoRepository.save(aluno);
    }
}
