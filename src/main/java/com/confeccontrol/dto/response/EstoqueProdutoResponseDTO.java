package com.confeccontrol.dto.response;

public class EstoqueProdutoResponseDTO {

    private Integer idEstoque;
    private ProdutoResponseDTO produto;
    private Integer quantidadeDisponivel;

    public EstoqueProdutoResponseDTO() {
    }

    public EstoqueProdutoResponseDTO(
            Integer idEstoque,
            ProdutoResponseDTO produto,
            Integer quantidadeDisponivel) {

        this.idEstoque = idEstoque;
        this.produto = produto;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public Integer getIdEstoque() {
        return idEstoque;
    }

    public void setIdEstoque(Integer idEstoque) {
        this.idEstoque = idEstoque;
    }

    public ProdutoResponseDTO getProduto() {
        return produto;
    }

    public void setProduto(ProdutoResponseDTO produto) {
        this.produto = produto;
    }

    public Integer getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(Integer quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
    }
}
