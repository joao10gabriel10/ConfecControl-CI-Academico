package com.confeccontrol.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class FichaTecnicaItemRequestDTO {

    @NotNull(message = "A ficha técnica é obrigatória.")
    private Integer idFichaTecnica;

    @NotNull(message = "A matéria-prima é obrigatória.")
    private Integer idMateriaPrima;

    @NotNull(message = "A quantidade necessária é obrigatória.")
    @DecimalMin(value = "0.001", inclusive = true, message = "A quantidade necessária deve ser maior que zero.")
    @Digits(integer = 16, fraction = 3, message = "A quantidade necessária deve possuir no máximo 16 dígitos inteiros e 3 casas decimais.")
    private BigDecimal quantidadeNecessaria;

    public FichaTecnicaItemRequestDTO() {
    }

    public Integer getIdFichaTecnica() {
        return idFichaTecnica;
    }

    public void setIdFichaTecnica(Integer idFichaTecnica) {
        this.idFichaTecnica = idFichaTecnica;
    }

    public Integer getIdMateriaPrima() {
        return idMateriaPrima;
    }

    public void setIdMateriaPrima(Integer idMateriaPrima) {
        this.idMateriaPrima = idMateriaPrima;
    }

    public BigDecimal getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public void setQuantidadeNecessaria(BigDecimal quantidadeNecessaria) {
        this.quantidadeNecessaria = quantidadeNecessaria;
    }

}
