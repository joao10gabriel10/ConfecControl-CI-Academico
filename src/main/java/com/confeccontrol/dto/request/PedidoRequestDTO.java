package com.confeccontrol.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class PedidoRequestDTO {

    private String condicaoPagamento;
    private LocalDate vencimentoAcordado;
    public String getCondicaoPagamento() { return condicaoPagamento; }
    public void setCondicaoPagamento(String value) { condicaoPagamento = value; }
    public LocalDate getVencimentoAcordado() { return vencimentoAcordado; }
    public void setVencimentoAcordado(LocalDate value) { vencimentoAcordado = value; }

    @NotNull(message = "A data do pedido é obrigatória.")
    private LocalDate dataPedido;

    @NotBlank(message = "O status do pedido é obrigatório.")
    private String status;

    @NotBlank(message = "A forma de pagamento é obrigatória.")
    private String formaPagamento;

    @NotNull(message = "A quantidade de parcelas é obrigatória.")
    @Min(value = 1, message = "A quantidade de parcelas deve ser no mínimo 1.")
    @tools.jackson.databind.annotation.JsonDeserialize(using = QuantidadeEtapaDeserializer.class)
    private Integer parcelas;

    @NotNull(message = "O valor total é obrigatório.")
    @Positive(message = "O valor total deve ser maior que zero.")
    private Double valorTotal;

    @NotNull(message = "O cliente é obrigatório.")
    private Integer idCliente;

    public PedidoRequestDTO() {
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

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }
}
