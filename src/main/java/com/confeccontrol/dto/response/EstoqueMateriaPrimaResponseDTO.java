package com.confeccontrol.dto.response;

import java.math.BigDecimal;

public class EstoqueMateriaPrimaResponseDTO {

    private Integer idEstoqueMateriaPrima;
    private MateriaPrimaResponseDTO materiaPrima;
    private BigDecimal quantidadeDisponivel;

    public EstoqueMateriaPrimaResponseDTO() {
    }

    public EstoqueMateriaPrimaResponseDTO(Integer idEstoqueMateriaPrima,
            MateriaPrimaResponseDTO materiaPrima, BigDecimal quantidadeDisponivel) {
        this.idEstoqueMateriaPrima = idEstoqueMateriaPrima;
        this.materiaPrima = materiaPrima;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public Integer getIdEstoqueMateriaPrima() {
        return idEstoqueMateriaPrima;
    }

    public void setIdEstoqueMateriaPrima(Integer idEstoqueMateriaPrima) {
        this.idEstoqueMateriaPrima = idEstoqueMateriaPrima;
    }

    public MateriaPrimaResponseDTO getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrimaResponseDTO materiaPrima) {
        this.materiaPrima = materiaPrima;
    }

    public BigDecimal getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(BigDecimal quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
    }
}
