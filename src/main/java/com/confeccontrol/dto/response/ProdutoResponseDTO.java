package com.confeccontrol.dto.response;

import java.math.BigDecimal;

public class ProdutoResponseDTO {

    private Integer idProduto;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private CategoriaProdutoResponseDTO categoria;

    public ProdutoResponseDTO() {
    }

    public ProdutoResponseDTO(
            Integer idProduto,
            String nome,
            String descricao,
            BigDecimal preco,
            CategoriaProdutoResponseDTO categoria) {

        this.idProduto = idProduto;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
    }

    public Integer getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public CategoriaProdutoResponseDTO getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaProdutoResponseDTO categoria) {
        this.categoria = categoria;
    }
}