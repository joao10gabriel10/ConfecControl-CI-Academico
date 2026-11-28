package com.confeccontrol.service;

import java.util.LinkedHashMap;
import java.util.Objects;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.ClienteRequestDTO;
import com.confeccontrol.exception.CadastroValidationException;
import com.confeccontrol.model.Cliente;

@Component
public class ClienteCadastroValidator {
    private final Validator validator;
    public ClienteCadastroValidator(Validator validator) { this.validator = validator; }

    public static String digitosTelefone(String value) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        return (digits.length() == 12 || digits.length() == 13) && digits.startsWith("55")
                ? digits.substring(2) : digits;
    }

    public ClienteRequestDTO validar(ClienteRequestDTO input, Cliente original) {
        var result = new ClienteRequestDTO();
        var errors = new LinkedHashMap<String, String>();
        boolean nomeMudou = original == null || !Objects.equals(original.getNome(), input.getNome());
        boolean telefoneMudou = original == null || !Objects.equals(original.getTelefone(), input.getTelefone());
        boolean emailMudou = original == null || !Objects.equals(original.getEmail(), input.getEmail());
        result.setNome(nomeMudou && input.getNome() != null ? input.getNome().strip() : input.getNome());
        result.setTelefone(telefoneMudou ? digitosTelefone(input.getTelefone()) : input.getTelefone());
        String email = input.getEmail();
        result.setEmail(emailMudou && email != null ? (email.isBlank() ? null : email.strip()) : email);
        if (nomeMudou) validarCampo(result, "nome", errors);
        if (emailMudou) validarCampo(result, "email", errors);
        if (telefoneMudou) {
            validarCampo(result, "telefone", errors);
            String raw = input.getTelefone();
            if (raw == null || !raw.strip().matches("\\+?[0-9() .\\s-]+")
                    || (raw.strip().startsWith("+") && !raw.strip().startsWith("+55"))
                    || !result.getTelefone().matches("[1-9]{2}[0-9]{8,9}")) {
                errors.put("telefone", "Informe um telefone brasileiro com DDD e 10 ou 11 dígitos.");
            }
        }
        if (!errors.isEmpty()) throw new CadastroValidationException(errors);
        return result;
    }

    private void validarCampo(ClienteRequestDTO dto, String field, LinkedHashMap<String, String> errors) {
        validator.validateProperty(dto, field).forEach(error -> errors.putIfAbsent(field, error.getMessage()));
    }
}
