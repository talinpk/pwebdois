package br.edu.colegiado.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotação para validar matrícula (REQNAOFUNC 10).
 * Evita retrabalho: use em Aluno e Professor.
 */
@Documented
@Constraint(validatedBy = MatriculaValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface MatriculaValida {

    String message() default "Matrícula inválida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
