package br.edu.colegiado.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validador da anotação @MatriculaValida (REQNAOFUNC 10).
 * Regra: matrícula não vazia, apenas dígitos ou alfanuméricos, tamanho mínimo.
 */
public class MatriculaValidator implements ConstraintValidator<MatriculaValida, String> {

    private static final Pattern MATRICULA_PATTERN = Pattern.compile("^[A-Za-z0-9]{5,20}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // campo opcional: null/blank não é erro; use @NotBlank junto se for obrigatório
        }
        return MATRICULA_PATTERN.matcher(value.trim()).matches();
    }
}
