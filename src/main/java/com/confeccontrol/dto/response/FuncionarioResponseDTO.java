package com.confeccontrol.dto.response;

import com.confeccontrol.model.TipoFuncionario;

public record FuncionarioResponseDTO(Long idFuncionario, String nome, String telefone,
        String email, TipoFuncionario tipo, Boolean ativo, SetorResponseDTO setor) {
}
