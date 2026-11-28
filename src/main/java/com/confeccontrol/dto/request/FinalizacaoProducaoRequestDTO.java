package com.confeccontrol.dto.request;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class FinalizacaoProducaoRequestDTO {
    @NotNull
    @Positive
    private Integer quantidadeProduzida;
    @NotNull
    private LocalDate dataFim;

    public Integer getQuantidadeProduzida() { return quantidadeProduzida; }
    public void setQuantidadeProduzida(Integer quantidade) { this.quantidadeProduzida = quantidade; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
}
