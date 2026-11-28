package com.confeccontrol.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class MovimentacaoMateriaPrimaRequestDTO {

    @NotNull(message = "A matéria-prima é obrigatória.")
    private Integer idMateriaPrima;

    @NotBlank(message = "O tipo de movimentação é obrigatório.")
    private String tipo;

    @NotNull(message = "A quantidade é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade deve ser maior que zero.")
    @Digits(integer = 16, fraction = 3, message = "A quantidade deve possuir no máximo 16 dígitos inteiros e 3 casas decimais.")
    private BigDecimal quantidade;

    @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres.")
    private String observacao;

    public MovimentacaoMateriaPrimaRequestDTO() {
    }

    public Integer getIdMateriaPrima() {
        return idMateriaPrima;
    }

    public void setIdMateriaPrima(Integer idMateriaPrima) {
        this.idMateriaPrima = idMateriaPrima;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

}
