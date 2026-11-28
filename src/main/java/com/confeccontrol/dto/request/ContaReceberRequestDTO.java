package com.confeccontrol.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ContaReceberRequestDTO {
    @NotNull(message = "O pedido é obrigatório.")
    private Integer idPedido;
    @NotNull(message = "O valor é obrigatório.")
    @Positive(message = "O valor deve ser maior que zero.")
    private Double valor;
    @NotBlank(message = "A forma de pagamento é obrigatória.")
    private String formaPagamento;
    @NotBlank(message = "O status é obrigatório.")
    private String status;
    @NotNull(message = "A data de vencimento é obrigatória.")
    private LocalDate dataVencimento;

    public ContaReceberRequestDTO() {
    }

    public Integer getIdPedido() { return idPedido; }
    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }
    public Double getValor() { return valor; }
    public void setValor(Double valor) { this.valor = valor; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate dataVencimento) { this.dataVencimento = dataVencimento; }
}
