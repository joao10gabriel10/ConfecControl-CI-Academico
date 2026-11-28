package com.confeccontrol.service;

import java.util.Objects;
import com.confeccontrol.dto.response.*;
import com.confeccontrol.exception.SessionContextInvalidException;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.UsuarioRepository;
import com.confeccontrol.security.UsuarioPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
public class SessionService {
    private final UsuarioRepository usuarios;

    public SessionService(UsuarioRepository usuarios) { this.usuarios = usuarios; }

    public MeResponseDTO me(UsuarioPrincipal principal) {
        if (principal == null || principal.idUsuario() == null || principal.login() == null
                || principal.tipo() == null || principal.versaoSeguranca() == null
                || principal.versaoSeguranca() < 0) throw new SessionContextInvalidException();
        var contexto = usuarios.findSessionContext(principal.idUsuario())
                .orElseThrow(SessionContextInvalidException::new);
        if (!Boolean.TRUE.equals(contexto.getAtivo())
                || !Objects.equals(principal.idUsuario(), contexto.getIdUsuario())
                || !Objects.equals(principal.login(), contexto.getLogin())
                || principal.tipo() != contexto.getTipo()
                || !Objects.equals(principal.versaoSeguranca(), contexto.getVersaoSeguranca()))
            throw new SessionContextInvalidException();

        if (contexto.getTipo() == TipoUsuario.ADMINISTRADOR) {
            if (contexto.getIdFuncionario() != null || contexto.getIdSetor() != null)
                throw new SessionContextInvalidException();
            return new MeResponseDTO(contexto.getIdUsuario(), contexto.getNome(), contexto.getLogin(),
                    contexto.getTipo(), true, null, null, AlcanceOperacional.GLOBAL);
        }
        if (contexto.getTipo() != TipoUsuario.ENCARREGADO || contexto.getIdFuncionario() == null
                || contexto.getTipoFuncionario() != TipoFuncionario.ENCARREGADO
                || !Boolean.TRUE.equals(contexto.getFuncionarioAtivo()) || contexto.getIdSetor() == null
                || !Boolean.TRUE.equals(contexto.getSetorAtivo())) throw new SessionContextInvalidException();
        return new MeResponseDTO(contexto.getIdUsuario(), contexto.getNome(), contexto.getLogin(),
                contexto.getTipo(), true,
                new MeResponseDTO.FuncionarioResumo(contexto.getIdFuncionario(), contexto.getNomeFuncionario()),
                new MeResponseDTO.SetorResumo(contexto.getIdSetor(), contexto.getNomeSetor()), AlcanceOperacional.SETORIAL);
    }
}
