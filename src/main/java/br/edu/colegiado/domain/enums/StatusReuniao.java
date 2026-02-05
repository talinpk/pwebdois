package br.edu.colegiado.domain.enums;

/**
 * Status da reunião para controle de sessão única (REQFUNC 10).
 * Apenas uma reunião pode estar EM_ANDAMENTO por vez.
 */
public enum StatusReuniao {
    AGENDADA,
    EM_ANDAMENTO,
    ENCERRADA
}
