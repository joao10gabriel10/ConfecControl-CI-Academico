package com.confeccontrol.dto.request;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
public record RecebimentoRequestDTO(@NotNull @Positive BigDecimal valor, @NotNull LocalDate dataRecebimento, @NotBlank String formaRecebida) {}
