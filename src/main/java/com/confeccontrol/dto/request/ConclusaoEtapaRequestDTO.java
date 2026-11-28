package com.confeccontrol.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Quantidades da operação; autoria e horários são exclusivos do servidor. */
public record ConclusaoEtapaRequestDTO(
        @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
        @NotNull @PositiveOrZero Integer quantidadeProcessada,
        @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
        @NotNull @PositiveOrZero Integer quantidadePerdida) {}
