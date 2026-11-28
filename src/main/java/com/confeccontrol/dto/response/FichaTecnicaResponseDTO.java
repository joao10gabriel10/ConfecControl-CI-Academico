package com.confeccontrol.dto.response;

import java.time.LocalDate;

public class FichaTecnicaResponseDTO {

    private Integer idFichaTecnica;

    private ProdutoResponseDTO produto;

    private Integer versao;

    private Boolean ativo;

    private LocalDate dataCriacao;

    public FichaTecnicaResponseDTO() {
    }

    public FichaTecnicaResponseDTO(Integer idFichaTecnica, ProdutoResponseDTO produto, Integer versao, Boolean ativo, LocalDate dataCriacao) {
        this.idFichaTecnica = idFichaTecnica;
        this.produto = produto;
        this.versao = versao;
        this.ativo = ativo;
        this.dataCriacao = dataCriacao;
    }

    public Integer getIdFichaTecnica() {
        return idFichaTecnica;
    }

    public void setIdFichaTecnica(Integer idFichaTecnica) {
        this.idFichaTecnica = idFichaTecnica;
    }

    public ProdutoResponseDTO getProduto() {
        return produto;
    }

    public void setProduto(ProdutoResponseDTO produto) {
        this.produto = produto;
    }

    public Integer getVersao() {
        return versao;
    }

    public void setVersao(Integer versao) {
        this.versao = versao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

}
