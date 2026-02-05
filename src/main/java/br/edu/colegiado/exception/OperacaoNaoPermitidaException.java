package br.edu.colegiado.exception;

/**
 * Exceção de regra de negócio: operação não permitida no estado atual.
 * Tratada pelo @ControllerAdvice para exibir mensagem amigável (REQNAOFUNC 5).
 */
public class OperacaoNaoPermitidaException extends RuntimeException {

    public OperacaoNaoPermitidaException(String message) {
        super(message);
    }

    public OperacaoNaoPermitidaException(String message, Throwable cause) {
        super(message, cause);
    }
}
