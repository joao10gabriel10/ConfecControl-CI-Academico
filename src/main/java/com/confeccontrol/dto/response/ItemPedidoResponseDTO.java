package com.confeccontrol.dto.response;

import java.math.BigDecimal;

public class ItemPedidoResponseDTO {

    private Integer idItemPedido;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private PedidoResponseDTO pedido;
    private ProdutoResponseDTO produto;

    public ItemPedidoResponseDTO() {
    }

    public ItemPedidoResponseDTO(
            Integer idItemPedido,
            Integer quantidade,
            BigDecimal precoUnitario,
            PedidoResponseDTO pedido,
            ProdutoResponseDTO produto) {

        this.idItemPedido = idItemPedido;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.pedido = pedido;
        this.produto = produto;
    }

    public Integer getIdItemPedido() {
        return idItemPedido;
    }

    public void setIdItemPedido(Integer idItemPedido) {
        this.idItemPedido = idItemPedido;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public PedidoResponseDTO getPedido() {
        return pedido;
    }

    public void setPedido(PedidoResponseDTO pedido) {
        this.pedido = pedido;
    }

    public ProdutoResponseDTO getProduto() {
        return produto;
    }

    public void setProduto(ProdutoResponseDTO produto) {
        this.produto = produto;
    }
}