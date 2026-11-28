package com.confeccontrol.dto.request;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

/** Quantidade zero e estado terminal sao definidos exclusivamente pelo servidor. */
public record EncerramentoPerdaTotalRequestDTO(@NotNull LocalDate dataFim) {}
