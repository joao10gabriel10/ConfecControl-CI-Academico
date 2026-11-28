package com.confeccontrol.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class MateriaPrimaRequestDTO {

    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    private String descricao;

    @NotBlank(message = "A unidade de medida é obrigatória.")
    private String unidadeMedida;

    @NotNull(message = "O estoque mínimo é obrigatório.")
    @DecimalMin(value = "0.0", inclusive = true, message = "O estoque mínimo não pode ser negativo.")
    @Digits(integer = 16, fraction = 3, message = "O estoque mínimo deve possuir no máximo 16 dígitos inteiros e 3 casas decimais.")
    private BigDecimal estoqueMinimo;

    @NotNull(message = "O status ativo é obrigatório.")
    private Boolean ativo;

    public MateriaPrimaRequestDTO() {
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
