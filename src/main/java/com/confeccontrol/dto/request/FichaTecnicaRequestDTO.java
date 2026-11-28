package com.confeccontrol.dto.request;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class FichaTecnicaRequestDTO {

    @NotNull(message = "O produto é obrigatório.")
    private Integer idProduto;

    @NotNull(message = "A versão é obrigatória.")
    @Positive(message = "A versão deve ser maior que zero.")
    private Integer versao;

    @NotNull(message = "O status ativo é obrigatório.")
    private Boolean ativo;

    @NotNull(message = "A data de criação é obrigatória.")
    private LocalDate dataCriacao;

    public FichaTecnicaRequestDTO() {
    }

    public Integer getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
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
