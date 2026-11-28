package com.confeccontrol.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Column(name = "condicaoPagamento")
    private String condicaoPagamento;
    @Column(name = "vencimentoAcordado")
    private LocalDate vencimentoAcordado;
    public String getCondicaoPagamento() { return condicaoPagamento; }
    public void setCondicaoPagamento(String value) { condicaoPagamento = value; }
    public LocalDate getVencimentoAcordado() { return vencimentoAcordado; }
    public void setVencimentoAcordado(LocalDate value) { vencimentoAcordado = value; }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPedido")
    private Integer idPedido;

    @Column(name = "dataPedido")
    private LocalDate dataPedido;

    @Column(name = "status")
    private String status;

    @Column(name = "formaPagamento")
    private String formaPagamento;

    @Column(name = "parcelas")
    private Integer parcelas;

    @Column(name = "valorTotal")
    private Double valorTotal;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idCliente")
    private Cliente cliente;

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

    public Double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(Double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Integer getParcelas() {
        return parcelas;
    }

    public void setParcelas(Integer parcelas) {
        this.parcelas = parcelas;
    }
}
