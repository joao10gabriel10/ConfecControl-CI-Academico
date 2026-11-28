package com.confeccontrol.dto.response;

import java.time.LocalDate;

public class ProducaoResponseDTO {
    private boolean roteiroCongelado;
    public boolean isRoteiroCongelado() { return roteiroCongelado; }
    public void setRoteiroCongelado(boolean value) { roteiroCongelado = value; }
    private Integer idProducao;

    private LocalDate dataInicio;

    private LocalDate dataFim;

    private String status;

    private String origem;

    private Integer quantidadePlanejada;

    private Integer quantidadeProduzida;

    private ProdutoResponseDTO produto;

    private Integer idItemPedido;

    private Integer idFichaTecnicaUtilizada;
    private Integer versaoFichaTecnicaUtilizada;
    public Integer getIdFichaTecnicaUtilizada() { return idFichaTecnicaUtilizada; }
    public void setIdFichaTecnicaUtilizada(Integer id) { this.idFichaTecnicaUtilizada = id; }
    public Integer getVersaoFichaTecnicaUtilizada() { return versaoFichaTecnicaUtilizada; }
    public void setVersaoFichaTecnicaUtilizada(Integer versao) { this.versaoFichaTecnicaUtilizada = versao; }

    public ProducaoResponseDTO() {}

    public ProducaoResponseDTO(
            Integer idProducao,
            LocalDate dataInicio,
            LocalDate dataFim,
            String status,
            String origem,
            Integer quantidadePlanejada,
            Integer quantidadeProduzida,
            ProdutoResponseDTO produto,
            Integer idItemPedido) {
        this.idProducao = idProducao;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.status = status;
        this.origem = origem;
        this.quantidadePlanejada = quantidadePlanejada;
        this.quantidadeProduzida = quantidadeProduzida;
        this.produto = produto;
        this.idItemPedido = idItemPedido;
    }

    public Integer getIdProducao() {
        return idProducao;
    }

    public void setIdProducao(Integer idProducao) {
        this.idProducao = idProducao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public Integer getQuantidadePlanejada() {
        return quantidadePlanejada;
    }

    public void setQuantidadePlanejada(Integer quantidadePlanejada) {
        this.quantidadePlanejada = quantidadePlanejada;
    }

    public Integer getQuantidadeProduzida() {
        return quantidadeProduzida;
    }

    public void setQuantidadeProduzida(Integer quantidadeProduzida) {
        this.quantidadeProduzida = quantidadeProduzida;
    }

    public ProdutoResponseDTO getProduto() {
        return produto;
    }

    public void setProduto(ProdutoResponseDTO produto) {
        this.produto = produto;
    }

    public Integer getIdItemPedido() {
        return idItemPedido;
    }

    public void setIdItemPedido(Integer idItemPedido) {
        this.idItemPedido = idItemPedido;
    }

}
