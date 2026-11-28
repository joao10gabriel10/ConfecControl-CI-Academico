package com.confeccontrol.dto.response;

import java.time.LocalDate;

public class AjusteEstoqueResponseDTO {

    private Integer idAjuste;
    private ProdutoResponseDTO produto;
    private String tipoMovimentacao;
    private Integer quantidade;
    private LocalDate dataMovimentacao;
    private String observacao;

    public AjusteEstoqueResponseDTO() {
    }

    public AjusteEstoqueResponseDTO(
            Integer idAjuste,
            ProdutoResponseDTO produto,
            String tipoMovimentacao,
            Integer quantidade,
            LocalDate dataMovimentacao,
            String observacao) {
        this.idAjuste = idAjuste;
        this.produto = produto;
        this.tipoMovimentacao = tipoMovimentacao;
        this.quantidade = quantidade;
        this.dataMovimentacao = dataMovimentacao;
        this.observacao = observacao;
    }

    public Integer getIdAjuste() { return idAjuste; }
    public void setIdAjuste(Integer idAjuste) { this.idAjuste = idAjuste; }
    public ProdutoResponseDTO getProduto() { return produto; }
    public void setProduto(ProdutoResponseDTO produto) { this.produto = produto; }
    public String getTipoMovimentacao() { return tipoMovimentacao; }
    public void setTipoMovimentacao(String tipoMovimentacao) { this.tipoMovimentacao = tipoMovimentacao; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public LocalDate getDataMovimentacao() { return dataMovimentacao; }
    public void setDataMovimentacao(LocalDate dataMovimentacao) { this.dataMovimentacao = dataMovimentacao; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
