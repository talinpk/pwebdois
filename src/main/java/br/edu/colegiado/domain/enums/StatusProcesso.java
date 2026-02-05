package br.edu.colegiado.domain.enums;

/**
 * Diagrama de Estados do Processo (REQNAOFUNC).
 * Fluxo: CRIADO → DISTRIBUIDO → EM_PAUTA → JULGADO → ARQUIVADO
 */
public enum StatusProcesso {
    CRIADO,
    DISTRIBUIDO,
    EM_PAUTA,
    JULGADO,
    ARQUIVADO
}
