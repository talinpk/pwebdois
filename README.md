# Sistema de Gestão de Colegiado

Sistema em Spring Boot para gestão de processos, reuniões e votação de colegiado, organizado em 4 sprints conforme roteiro de implementação.

## Requisitos

- **Java 17+** (JDK – necessário ter `JAVA_HOME` configurado)
- **Maven:** não é obrigatório instalar; o projeto usa **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **PostgreSQL** (ou H2 em perfil `dev`)

## Configuração

### Banco de dados

- **Produção:** Configure `application.yml` com URL, usuário e senha do PostgreSQL.
- **Desenvolvimento:** Use o perfil `dev` para H2 em memória:
  ```bash
  mvn spring-boot:run -Dspring-boot.run.profiles=dev
  ```
  Ou defina `SPRING_PROFILES_ACTIVE=dev`.

Com o perfil `dev`, o sistema cria automaticamente:
- **Admin:** `admin@colegiado.edu.br` / `admin123`
- **Aluno:** `aluno@colegiado.edu.br` / `aluno123`
- Um curso e um assunto de exemplo

## Sprints implementados

### 1. Fundação e modelo de domínio
- Spring Boot com JPA, Security, Thymeleaf, Validation
- Entidades: Aluno, Professor, Curso, Colegiado, Assunto, Processo, Reunião, PautaReuniao, ParticipanteReuniao, Voto
- Enum `StatusProcesso` (CRIADO → DISTRIBUIDO → EM_PAUTA → JULGADO → ARQUIVADO)
- Anotação `@MatriculaValida` (REQNAOFUNC 10)

### 2. Fluxo principal e CRUDs
- CRUD Admin: Professor, Aluno, Curso, Colegiado, Assunto (padrão PRG)
- Perfil Aluno: cadastro de processo (REQFUNC 1) e upload de PDF (REQFUNC 16)
- Perfil Coordenador: listagem de processos e distribuição a relator (REQFUNC 8)
- Paginação real com `Pageable` (REQNAOFUNC 9)

### 3. Reuniões e votação
- Gestão de reuniões: criar, definir pauta e participantes (REQFUNC 9)
- Tela de apregoamento (REQFUNC 11): registrar votos por processo
- Cálculo: maioria dos votos; se maioria divergir do relator, resultado inverte
- Encerramento (REQFUNC 12): dados travados, processos marcados como JULGADO

### 4. Segurança e UI
- Spring Security com **RBAC**: Aluno não acessa CRUD de professores; Coordenador acessa reuniões; Admin acessa tudo
- Menu condicional por perfil (Thymeleaf `sec:authorize`)
- Thymeleaf Layout Dialect: layout base em `fragments/layout-base.html` (REQNAOFUNC 7)
- Paginação em listagem de processos

## Checklist de requisitos não funcionais

| Requisito    | Conferência                                      |
|-------------|---------------------------------------------------|
| Persistência| Hibernate/JPA com entidades e repositórios        |
| Interface   | Bootstrap 5 em tabelas e formulários              |
| Validação   | Mensagens de erro nos campos (Thymeleaf + Bean Validation) |
| Git         | Commits por membro da equipe                      |

## Executando

**Não precisa instalar Maven:** use o wrapper do projeto.

No **Git Bash** ou **PowerShell** (na pasta do projeto):

```bash
# Perfil dev = H2 em memória (não precisa de PostgreSQL)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No **CMD** (Prompt de Comando):

```cmd
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

**Requisito:** ter **Java 17** instalado e a variável **JAVA_HOME** apontando para a pasta do JDK (ex.: `C:\Program Files\Java\jdk-17`).

- Acesso: http://localhost:8080  
- Login: `admin@colegiado.edu.br` / `admin123`

## Refinamentos de regra de negócio e técnica

- **REQFUNC 11 – Voto do relator:** `Processo` possui `decisaoRelator` (favorável/desfavorável) e `parecer` (texto). O resultado do julgamento segue a regra: se a maioria seguir o relator, prevalece a decisão dele; se a maioria divergir, o resultado é o contrário da decisão do relator.
- **REQFUNC 10 – Sessão única ativa:** Apenas uma reunião pode estar com status `EM_ANDAMENTO` por vez. Fluxo: criar reunião (AGENDADA) → **Iniciar sessão** (valida se já existe outra em andamento) → definir pauta e apregoamento → encerrar.
- **REQFUNC 5 – Justificativa de voto:** A entidade `Voto` possui o campo `justificativa` (String). Na tela de apregoamento o professor pode informar texto ao registrar o voto.
- **REQFUNC 16 – Upload de PDF:** PDF permitido durante ou após a criação do processo, **somente enquanto o processo não tiver sido distribuído**. Validação em `ProcessoService.permitirUploadPdf`.
- **REQFUNC 12 – Imutabilidade:** Após encerrar a reunião, nenhuma alteração é permitida: `ReuniaoService` e `ProcessoService` verificam reunião encerrada e processo JULGADO antes de qualquer alteração.
- **Filtros dinâmicos (REQFUNC 2 e 7):** `ProcessoSpecification` + `JpaSpecificationExecutor`: o aluno pode filtrar por status ou assunto; o coordenador por aluno ou professor relator. Ordenação por data de criação.
- **Tratamento global de exceções (REQNAOFUNC 5):** `@ControllerAdvice` (`GlobalExceptionHandler`) captura `OperacaoNaoPermitidaException` e redireciona com `mensagemErro` em flash para exibição nas telas.
- **Emissão da Ata em PDF:** Botão "Emite PDF da ata" para reuniões encerradas; geração com OpenPDF em `AtaPdfService`.

## Estrutura de pastas

- `src/main/java/br/edu/colegiado/`
  - `config/` – Security, WebMvc, DataLoader
  - `domain/` – entidades e enums (`StatusReuniao` para sessão única)
  - `exception/` – `OperacaoNaoPermitidaException`
  - `repository/` – JPA repositories + `ProcessoSpecification`
  - `service/` – regras de negócio (incl. `AtaPdfService`)
  - `web/` – controllers + `GlobalExceptionHandler`
  - `validation/` – anotação e validador de matrícula
  - `security/` – UserDetails e UserDetailsService
- `src/main/resources/templates/` – Thymeleaf (admin, processo, reuniao, fragments)
