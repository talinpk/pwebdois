package br.edu.colegiado.web;

import br.edu.colegiado.exception.OperacaoNaoPermitidaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

/**
 * Tratamento global de exceções para exibir mensagens amigáveis em todas as telas (REQNAOFUNC 5).
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OperacaoNaoPermitidaException.class)
    public RedirectView handleOperacaoNaoPermitida(OperacaoNaoPermitidaException ex,
                                                   RedirectAttributes redirect,
                                                   HttpServletRequest request) {
        redirect.addFlashAttribute("mensagemErro", ex.getMessage());
        String referer = request.getHeader("Referer");
        String path = "/";
        if (referer != null && !referer.isEmpty()) {
            try {
                int idx = referer.indexOf(request.getContextPath());
                if (idx >= 0) {
                    path = referer.substring(idx + request.getContextPath().length());
                } else {
                    int slash = referer.indexOf("/", referer.indexOf("://") + 3);
                    if (slash > 0) path = referer.substring(slash);
                }
            } catch (Exception ignored) { }
        }
        if (path.isEmpty()) path = "/";
        RedirectView rv = new RedirectView(path);
        rv.setContextRelative(true);
        return rv;
    }
}
