package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.UsuarioCreateRequestDTO;
import com.confeccontrol.dto.request.UsuarioUpdateRequestDTO;
import com.confeccontrol.dto.response.UsuarioResponseDTO;
import com.confeccontrol.model.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioCreateRequestDTO dto) {
        Usuario usuario = new Usuario();

        usuario.setNome(dto.getNome());
        usuario.setLogin(dto.getLogin());
        usuario.setSenha(dto.getSenha());
        usuario.setTipo(dto.getTipo());
        usuario.setAtivo(dto.getAtivo());

        return usuario;
    }

    public void updateEntity(
            Usuario usuario,
            UsuarioUpdateRequestDTO dto) {

        usuario.setNome(dto.getNome());
        usuario.setLogin(dto.getLogin());
        usuario.setTipo(dto.getTipo());
        usuario.setAtivo(dto.getAtivo());
    }

    public UsuarioResponseDTO toResponse(Usuario usuario) {
        var response = new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getLogin(),
                usuario.getTipo(), usuario.getAtivo());
        if (usuario.getFuncionario() != null) {
            response.setFuncionario(new UsuarioResponseDTO.FuncionarioResumo(
                    usuario.getFuncionario().getIdFuncionario(), usuario.getFuncionario().getNome()));
        }
        return response;
    }
}
