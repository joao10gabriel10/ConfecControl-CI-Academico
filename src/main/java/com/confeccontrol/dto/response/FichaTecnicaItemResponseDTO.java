package com.confeccontrol.dto.response;

import java.math.BigDecimal;

public class FichaTecnicaItemResponseDTO {

    private Integer idFichaTecnicaItem;

    private Integer idFichaTecnica;

    private MateriaPrimaResponseDTO materiaPrima;

    private BigDecimal quantidadeNecessaria;

    public FichaTecnicaItemResponseDTO() {
    }

    public FichaTecnicaItemResponseDTO(Integer idFichaTecnicaItem, Integer idFichaTecnica, MateriaPrimaResponseDTO materiaPrima, BigDecimal quantidadeNecessaria) {
        this.idFichaTecnicaItem = idFichaTecnicaItem;
        this.idFichaTecnica = idFichaTecnica;
        this.materiaPrima = materiaPrima;
        this.quantidadeNecessaria = quantidadeNecessaria;
    }

    public Integer getIdFichaTecnicaItem() {
        return idFichaTecnicaItem;
    }

    public void setIdFichaTecnicaItem(Integer idFichaTecnicaItem) {
        this.idFichaTecnicaItem = idFichaTecnicaItem;
    }

    public Integer getIdFichaTecnica() {
        return idFichaTecnica;
    }

    public void setIdFichaTecnica(Integer idFichaTecnica) {
        this.idFichaTecnica = idFichaTecnica;
    }

    public MateriaPrimaResponseDTO getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrimaResponseDTO materiaPrima) {
        this.materiaPrima = materiaPrima;
    }

    public BigDecimal getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public void setQuantidadeNecessaria(BigDecimal quantidadeNecessaria) {
        this.quantidadeNecessaria = quantidadeNecessaria;
    }

}
