package com.confeccontrol.exception;

import java.util.Map;

/** Validação contextual: campos legados inalterados não precisam ser regravados. */
public class CadastroValidationException extends RuntimeException {
    private final Map<String, String> fieldErrors;
    public CadastroValidationException(Map<String, String> fieldErrors) {
        super("Existem campos inválidos.");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
}
