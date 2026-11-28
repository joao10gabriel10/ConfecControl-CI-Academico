package com.confeccontrol.security;
import java.io.IOException;
import com.confeccontrol.repository.UsuarioRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;
/** Registrado somente na SecurityFilterChain, após carregar o contexto. */
public class SessionRevalidationFilter extends OncePerRequestFilter {
    private final UsuarioRepository usuarios;
    private final SecurityJsonErrors errors;
    private final SecurityContextLogoutHandler logout = new SecurityContextLogoutHandler();
    public SessionRevalidationFilter(UsuarioRepository usuarios, SecurityJsonErrors errors, SecurityContextRepository contexts) {
        this.usuarios = usuarios; this.errors = errors;
        logout.setSecurityContextRepository(contexts);
    }
    @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            boolean valido = auth.getPrincipal() instanceof UsuarioPrincipal principal
                    && usuarios.findById(principal.idUsuario()).map(principal::corresponde).orElse(false)
                    && (principal.tipo() != com.confeccontrol.model.TipoUsuario.ENCARREGADO
                        || usuarios.countVinculoOperacionalValido(principal.idUsuario()) == 1);
            if (!valido) {
                logout.logout(req, res, auth);
                errors.write(req, res, 401, "Autenticação necessária."); return;
            }
        }
        chain.doFilter(req, res);
    }
}
