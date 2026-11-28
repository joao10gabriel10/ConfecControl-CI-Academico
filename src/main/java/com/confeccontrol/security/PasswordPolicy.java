package com.confeccontrol.security;

import java.nio.charset.StandardCharsets;
import com.confeccontrol.exception.BusinessException;

public final class PasswordPolicy {
    private PasswordPolicy() { }
    public static void validar(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < 6 || senha.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new BusinessException("A senha deve ter pelo menos 6 caracteres e no máximo 72 bytes em UTF-8.");
    }
}
