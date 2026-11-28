package com.confeccontrol.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MovimentacaoMateriaPrimaResponseDTO {

    private Integer idMovimentacaoMateriaPrima;

    private MateriaPrimaResponseDTO materiaPrima;

    private String tipo;

    private BigDecimal quantidade;

    private LocalDateTime dataMovimentacao;

    private String observacao;

    private Integer idProducao;
    private String origem;
    private BigDecimal quantidadeNecessariaSnapshot;
    private String unidadeMedidaSnapshot;
    public Integer getIdProducao() { return idProducao; }
    public void setIdProducao(Integer valor) { this.idProducao = valor; }
    public String getOrigem() { return origem; }
    public void setOrigem(String valor) { this.origem = valor; }
    public BigDecimal getQuantidadeNecessariaSnapshot() { return quantidadeNecessariaSnapshot; }
    public void setQuantidadeNecessariaSnapshot(BigDecimal valor) { this.quantidadeNecessariaSnapshot = valor; }
    public String getUnidadeMedidaSnapshot() { return unidadeMedidaSnapshot; }
    public void setUnidadeMedidaSnapshot(String valor) { this.unidadeMedidaSnapshot = valor; }

    public MovimentacaoMateriaPrimaResponseDTO() {
    }

    public MovimentacaoMateriaPrimaResponseDTO(Integer idMovimentacaoMateriaPrima, MateriaPrimaResponseDTO materiaPrima, String tipo, BigDecimal quantidade, LocalDateTime dataMovimentacao, String observacao) {
        this.idMovimentacaoMateriaPrima = idMovimentacaoMateriaPrima;
        this.materiaPrima = materiaPrima;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.dataMovimentacao = dataMovimentacao;
        this.observacao = observacao;
    }

    public Integer getIdMovimentacaoMateriaPrima() {
        return idMovimentacaoMateriaPrima;
    }

    public void setIdMovimentacaoMateriaPrima(Integer idMovimentacaoMateriaPrima) {
        this.idMovimentacaoMateriaPrima = idMovimentacaoMateriaPrima;
    }

    public MateriaPrimaResponseDTO getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrimaResponseDTO materiaPrima) {
        this.materiaPrima = materiaPrima;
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

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

}
