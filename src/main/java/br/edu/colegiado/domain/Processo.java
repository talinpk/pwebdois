package br.edu.colegiado.domain;

import br.edu.colegiado.domain.enums.StatusProcesso;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "processo")
@NamedEntityGraph(name = "Processo.listagem", attributeNodes = {
    @NamedAttributeNode("aluno"),
    @NamedAttributeNode("assunto"),
    @NamedAttributeNode("relator")
})
public class Processo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assunto_id", nullable = false)
    private Assunto assunto;

    @Size(max = 2000)
    @Column(length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusProcesso status = StatusProcesso.CRIADO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "relator_id")
    private Professor relator;

    /** Decisão do relator antes do julgamento coletivo (REQFUNC 11): true = favorável, false = desfavorável. */
    @Column(name = "decisao_relator")
    private Boolean decisaoRelator;

    /** Parecer do relator (texto ou referência) antes do julgamento. */
    @Size(max = 4000)
    @Column(name = "parecer", length = 4000)
    private String parecer;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    /** Caminho do PDF anexado (REQFUNC 16). */
    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reuniao_id")
    private Reuniao reuniao;

    /** Resultado após julgamento: favorável ou desfavorável. Preenchido ao encerrar sessão. */
    @Column(name = "resultado_favoravel")
    private Boolean resultadoFavoravel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public Assunto getAssunto() {
        return assunto;
    }

    public void setAssunto(Assunto assunto) {
        this.assunto = assunto;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusProcesso getStatus() {
        return status;
    }

    public void setStatus(StatusProcesso status) {
        this.status = status;
    }

    public Professor getRelator() {
        return relator;
    }

    public void setRelator(Professor relator) {
        this.relator = relator;
    }

    public Boolean getDecisaoRelator() {
        return decisaoRelator;
    }

    public void setDecisaoRelator(Boolean decisaoRelator) {
        this.decisaoRelator = decisaoRelator;
    }

    public String getParecer() {
        return parecer;
    }

    public void setParecer(String parecer) {
        this.parecer = parecer;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public Reuniao getReuniao() {
        return reuniao;
    }

    public void setReuniao(Reuniao reuniao) {
        this.reuniao = reuniao;
    }

    public Boolean getResultadoFavoravel() {
        return resultadoFavoravel;
    }

    public void setResultadoFavoravel(Boolean resultadoFavoravel) {
        this.resultadoFavoravel = resultadoFavoravel;
    }
}
