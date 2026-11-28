package com.confeccontrol.dto.response;

import com.confeccontrol.model.TipoUsuario;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record MeResponseDTO(Long idUsuario, String nome, String login, TipoUsuario tipo,
        Boolean ativo, FuncionarioResumo funcionario, SetorResumo setor, AlcanceOperacional alcance) {
    public record FuncionarioResumo(Long idFuncionario, String nome) {}
    public record SetorResumo(Integer idSetor, String nome) {}
}
