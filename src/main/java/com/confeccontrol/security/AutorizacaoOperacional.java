package com.confeccontrol.security;

import java.util.Objects;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.UsuarioRepository;
import com.confeccontrol.exception.SessionContextInvalidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Adquire somente o usuario, depois da producao nos comandos operacionais. */
@Component
public class AutorizacaoOperacional {
    private final UsuarioRepository usuarios;

    public AutorizacaoOperacional(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    public record Contexto(Usuario autor, Integer idSetor) {
        public void exigirSetor(Integer setorEtapa) {
            if (autor.getTipo() != TipoUsuario.ADMINISTRADOR
                    && (setorEtapa == null || !Objects.equals(idSetor, setorEtapa)))
                throw negado();
        }
    }

    /** Exige transacao: o lock estabiliza identidade e vinculo ate o commit. */
    public Contexto identificar() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof UsuarioPrincipal principal)) throw negado();
        var usuario = usuarios.lockByLogin(principal.login()).orElseThrow(SessionContextInvalidException::new);
        if (!Objects.equals(usuario.getIdUsuario(), principal.idUsuario()) || !principal.corresponde(usuario))
            throw new SessionContextInvalidException();
        if (usuario.getTipo() == TipoUsuario.ADMINISTRADOR) return new Contexto(usuario, null);
        if (usuario.getTipo() != TipoUsuario.ENCARREGADO) throw negado();
        // Projecao escalar atual; nao reutiliza entidades possivelmente carregadas antes do lock.
        var vinculo = usuarios.findSessionContext(usuario.getIdUsuario()).orElseThrow(SessionContextInvalidException::new);
        if (vinculo.getIdFuncionario() == null || vinculo.getTipoFuncionario() != TipoFuncionario.ENCARREGADO
                || !Boolean.TRUE.equals(vinculo.getFuncionarioAtivo()) || vinculo.getIdSetor() == null
                || !Boolean.TRUE.equals(vinculo.getSetorAtivo())) throw new SessionContextInvalidException();
        return new Contexto(usuario, vinculo.getIdSetor());
    }

    private static AccessDeniedException negado() { return new AccessDeniedException("Acesso nao permitido."); }
}
