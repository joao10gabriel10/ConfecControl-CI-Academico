package com.confeccontrol.controller;
import java.util.Map;
import com.confeccontrol.dto.response.MeResponseDTO;
import com.confeccontrol.exception.SessionContextInvalidException;
import com.confeccontrol.security.UsuarioPrincipal;
import com.confeccontrol.service.SessionService;
import com.confeccontrol.security.SecurityJsonErrors;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
@RestController
public class SessionController {
    private final SessionService sessions;
    private final SecurityJsonErrors errors;
    private final SecurityContextLogoutHandler logout = new SecurityContextLogoutHandler();
    public SessionController(SessionService sessions, SecurityJsonErrors errors, SecurityContextRepository contexts) {
        this.sessions = sessions;
        this.errors = errors;
        logout.setSecurityContextRepository(contexts);
    }
    @GetMapping("/csrf") public Map<String,String> csrf(CsrfToken token) {
        return Map.of("headerName",token.getHeaderName(),"parameterName",token.getParameterName(),"token",token.getToken());
    }
    @GetMapping("/me") public MeResponseDTO me(@AuthenticationPrincipal UsuarioPrincipal principal,
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        try { return sessions.me(principal); }
        catch (SessionContextInvalidException exception) {
            logout.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
            errors.write(request, response, 401, "Autenticação necessária.");
            return null;
        }
    }
}
