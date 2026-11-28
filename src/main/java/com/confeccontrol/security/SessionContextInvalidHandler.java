package com.confeccontrol.security;

import java.io.IOException;
import com.confeccontrol.exception.SessionContextInvalidException;
import jakarta.servlet.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

/** Uma invalidacao descoberta dentro da transacao tambem encerra a sessao HTTP. */
@RestControllerAdvice
public class SessionContextInvalidHandler {
    private final SecurityJsonErrors errors;
    private final SecurityContextLogoutHandler logout = new SecurityContextLogoutHandler();

    public SessionContextInvalidHandler(SecurityJsonErrors errors, SecurityContextRepository contexts) {
        this.errors = errors; logout.setSecurityContextRepository(contexts);
    }

    @ExceptionHandler(SessionContextInvalidException.class)
    public void invalidar(SessionContextInvalidException exception, HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        logout.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        errors.write(request, response, 401, "Autenticação necessária.");
    }
}
