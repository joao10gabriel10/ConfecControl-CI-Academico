package com.confeccontrol.dto.response;

import java.time.LocalDate;

public class PedidoResponseDTO {

    private String condicaoPagamento;
    private LocalDate vencimentoAcordado;
    public String getCondicaoPagamento() { return condicaoPagamento; }
    public void setCondicaoPagamento(String value) { condicaoPagamento = value; }
    public LocalDate getVencimentoAcordado() { return vencimentoAcordado; }
    public void setVencimentoAcordado(LocalDate value) { vencimentoAcordado = value; }

    private Integer idPedido;
    private LocalDate dataPedido;
    private String status;
    private String formaPagamento;
    private Integer parcelas;
    private Double valorTotal;
    private ClienteResponseDTO cliente;

    public PedidoResponseDTO() {
    }

    public PedidoResponseDTO(
            Integer idPedido,
            LocalDate dataPedido,
            String status,
            String formaPagamento,
            Integer parcelas,
            Double valorTotal,
            ClienteResponseDTO cliente) {

        this.idPedido = idPedido;
        this.dataPedido = dataPedido;
        this.status = status;
        this.formaPagamento = formaPagamento;
        this.parcelas = parcelas;
        this.valorTotal = valorTotal;
        this.cliente = cliente;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public Integer getParcelas() {
        return parcelas;
    }

    public void setParcelas(Integer parcelas) {
        this.parcelas = parcelas;
    }

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public ClienteResponseDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteResponseDTO cliente) {
        this.cliente = cliente;
    }
}
