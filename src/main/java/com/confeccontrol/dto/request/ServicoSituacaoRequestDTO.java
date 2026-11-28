package com.confeccontrol.dto.request;

import jakarta.validation.constraints.NotNull;

/** Situação é alterada somente pelo endpoint dedicado, nunca pelo cadastro. */
public record ServicoSituacaoRequestDTO(
        @NotNull(message = "A situação do serviço é obrigatória.") Boolean ativo) {
}
