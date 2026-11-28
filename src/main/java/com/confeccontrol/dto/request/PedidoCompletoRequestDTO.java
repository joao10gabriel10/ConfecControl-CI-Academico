package com.confeccontrol.dto.request;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public class PedidoCompletoRequestDTO extends PedidoRequestDTO {
    @NotEmpty(message = "Inclua pelo menos um item.")
    @Valid
    private List<@NotNull @Valid Item> itens;
    public List<Item> getItens() { return itens; }
    public void setItens(List<Item> itens) { this.itens = itens; }
    public static class Item {
        @NotNull @Positive private Integer idProduto;
        @NotNull @Positive
        @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
        private Integer quantidade;
        @NotNull @Positive private BigDecimal precoUnitario;
        public Integer getIdProduto() { return idProduto; }
        public void setIdProduto(Integer id) { idProduto = id; }
        public Integer getQuantidade() { return quantidade; }
        public void setQuantidade(Integer value) { quantidade = value; }
        public BigDecimal getPrecoUnitario() { return precoUnitario; }
        public void setPrecoUnitario(BigDecimal value) { precoUnitario = value; }
    }
}
