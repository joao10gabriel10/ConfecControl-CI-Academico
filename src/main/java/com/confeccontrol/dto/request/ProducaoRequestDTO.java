package com.confeccontrol.dto.request;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class ProducaoRequestDTO {
    @NotNull
    private LocalDate dataInicio;

    private LocalDate dataFim;

    @NotBlank
    private String status;

    @NotBlank
    private String origem;

    @NotNull
    @Positive
    @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
    private Integer quantidadePlanejada;

    @NotNull
    @PositiveOrZero
    @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
    private Integer quantidadeProduzida;

    @NotNull
    private Integer idProduto;

    private Integer idItemPedido;

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public Integer getQuantidadePlanejada() {
        return quantidadePlanejada;
    }

    public void setQuantidadePlanejada(Integer quantidadePlanejada) {
        this.quantidadePlanejada = quantidadePlanejada;
    }

    public Integer getQuantidadeProduzida() {
        return quantidadeProduzida;
    }

    public void setQuantidadeProduzida(Integer quantidadeProduzida) {
        this.quantidadeProduzida = quantidadeProduzida;
    }

    public Integer getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
    }

    public Integer getIdItemPedido() {
        return idItemPedido;
    }

    public void setIdItemPedido(Integer idItemPedido) {
        this.idItemPedido = idItemPedido;
    }

}
