package com.confeccontrol.dto.response;

import java.time.LocalDate;

public class ContaReceberResponseDTO {
    private Integer idContaReceber;
    private PedidoResponseDTO pedido;
    private Double valor;
    private String formaPagamento;
    private String status;
    private LocalDate dataVencimento;

    public ContaReceberResponseDTO() {
    }

    public ContaReceberResponseDTO(Integer idContaReceber, PedidoResponseDTO pedido, Double valor,
            String formaPagamento, String status, LocalDate dataVencimento) {
        this.idContaReceber = idContaReceber;
        this.pedido = pedido;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.status = status;
        this.dataVencimento = dataVencimento;
    }

    public Integer getIdContaReceber() { return idContaReceber; }
    public void setIdContaReceber(Integer idContaReceber) { this.idContaReceber = idContaReceber; }
    public PedidoResponseDTO getPedido() { return pedido; }
    public void setPedido(PedidoResponseDTO pedido) { this.pedido = pedido; }
    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
}
