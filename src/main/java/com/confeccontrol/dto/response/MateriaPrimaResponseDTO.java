package com.confeccontrol.dto.response;

import java.math.BigDecimal;

public class MateriaPrimaResponseDTO {

    private Integer idMateriaPrima;

    private String nome;

    private String descricao;

    private String unidadeMedida;

    private BigDecimal estoqueMinimo;

    private Boolean ativo;

    public MateriaPrimaResponseDTO() {
    }

    public MateriaPrimaResponseDTO(
            Integer idMateriaPrima,
            String nome,
            String descricao,
            String unidadeMedida,
            BigDecimal estoqueMinimo,
            Boolean ativo) {
        this.idMateriaPrima = idMateriaPrima;
        this.nome = nome;
        this.descricao = descricao;
        this.unidadeMedida = unidadeMedida;
        this.estoqueMinimo = estoqueMinimo;
        this.ativo = ativo;
    }

    public Integer getIdMateriaPrima() {
        return idMateriaPrima;
    }

    public void setIdMateriaPrima(Integer idMateriaPrima) {
        this.idMateriaPrima = idMateriaPrima;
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

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

}
