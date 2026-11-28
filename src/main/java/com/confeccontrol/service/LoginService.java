package com.confeccontrol.service;
import com.confeccontrol.dto.request.LoginRequestDTO;
import com.confeccontrol.dto.response.LoginResponseDTO;
import com.confeccontrol.exception.InvalidCredentialsException;
import com.confeccontrol.repository.UsuarioRepository;
import com.confeccontrol.security.UsuarioPrincipal;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
@Service
public class LoginService {
    private final AuthenticationManager manager;
    private final SessionAuthenticationStrategy sessions;
    private final SecurityContextRepository contexts;
    private final UsuarioRepository usuarios;
    public LoginService(AuthenticationManager manager, SessionAuthenticationStrategy sessions, SecurityContextRepository contexts, UsuarioRepository usuarios) {
        this.manager=manager; this.sessions=sessions; this.contexts=contexts; this.usuarios=usuarios;
    }
    public LoginResponseDTO login(LoginRequestDTO dto, HttpServletRequest request, HttpServletResponse response) {
        try {
            var auth=manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(dto.getLogin(),dto.getSenha()));
            if (!(auth.getPrincipal() instanceof UsuarioPrincipal principal))
                throw new BadCredentialsException("Credenciais inválidas.");
            var u=usuarios.findById(principal.idUsuario()).orElseThrow(() -> new BadCredentialsException("Credenciais inválidas."));
            if (!principal.corresponde(u)) throw new BadCredentialsException("Credenciais inválidas.");
            sessions.onAuthentication(auth,request,response);
            var context=SecurityContextHolder.createEmptyContext(); context.setAuthentication(auth);
            SecurityContextHolder.setContext(context); contexts.saveContext(context,request,response);
            return new LoginResponseDTO(u.getIdUsuario(),u.getNome(),u.getLogin(),u.getTipo(),u.getAtivo());
        } catch(AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            throw new InvalidCredentialsException("Login ou senha inválidos.");
        }
    }
}
