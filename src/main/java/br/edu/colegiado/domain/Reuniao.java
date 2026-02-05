package br.edu.colegiado.domain;

import br.edu.colegiado.domain.enums.StatusReuniao;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reuniao")
public class Reuniao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "colegiado_id", nullable = false)
    private Colegiado colegiado;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    /** Coordenador que criou a reunião (REQFUNC 9). */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coordenador_id", nullable = false)
    private Professor coordenador;

    @Column(nullable = false)
    private boolean encerrada = false;

    /** Status para sessão única ativa (REQFUNC 10): apenas uma EM_ANDAMENTO por vez. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_reuniao", nullable = false, length = 20)
    private StatusReuniao statusReuniao = StatusReuniao.AGENDADA;

    @Column(name = "data_encerramento")
    private LocalDateTime dataEncerramento;

    /** Pauta: processos que serão julgados (REQFUNC 9). */
    @OneToMany(mappedBy = "reuniao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordemPauta")
    private List<PautaReuniao> pauta = new ArrayList<>();

    /** Participantes da reunião (membros presentes). */
    @OneToMany(mappedBy = "reuniao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipanteReuniao> participantes = new ArrayList<>();

    /** Votos por processo (preenchidos durante o apregoamento). */
    @OneToMany(mappedBy = "reuniao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Voto> votos = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Colegiado getColegiado() {
        return colegiado;
    }

    public void setColegiado(Colegiado colegiado) {
        this.colegiado = colegiado;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Professor getCoordenador() {
        return coordenador;
    }

    public void setCoordenador(Professor coordenador) {
        this.coordenador = coordenador;
    }

    public boolean isEncerrada() {
        return encerrada;
    }

    public void setEncerrada(boolean encerrada) {
        this.encerrada = encerrada;
    }

    public StatusReuniao getStatusReuniao() {
        return statusReuniao;
    }

    public void setStatusReuniao(StatusReuniao statusReuniao) {
        this.statusReuniao = statusReuniao;
    }

    public LocalDateTime getDataEncerramento() {
        return dataEncerramento;
    }

    public void setDataEncerramento(LocalDateTime dataEncerramento) {
        this.dataEncerramento = dataEncerramento;
    }

    public List<PautaReuniao> getPauta() {
        return pauta;
    }

    public void setPauta(List<PautaReuniao> pauta) {
        this.pauta = pauta;
    }

    public List<ParticipanteReuniao> getParticipantes() {
        return participantes;
    }

    public void setParticipantes(List<ParticipanteReuniao> participantes) {
        this.participantes = participantes;
    }

    public List<Voto> getVotos() {
        return votos;
    }

    public void setVotos(List<Voto> votos) {
        this.votos = votos;
    }
}
