package com.confeccontrol.model;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "producao")
public class Producao {
    /** false: legado/ainda sem roteiro novo; true: roteiro operacional congelado. */
    @Column(name = "roteiroCongelado", nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean roteiroCongelado;

    public boolean isRoteiroCongelado() { return roteiroCongelado; }
    public void setRoteiroCongelado(boolean roteiroCongelado) { this.roteiroCongelado = roteiroCongelado; }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProducao")
    private Integer idProducao;

    @Column(name = "dataInicio")
    private LocalDate dataInicio;

    @Column(name = "dataFim")
    private LocalDate dataFim;

    @Column(name = "status")
    private String status;

    @Column(name = "origem")
    private String origem;

    @Column(name = "quantidadePlanejada")
    private Integer quantidadePlanejada;

    @Column(name = "quantidadeProduzida")
    private Integer quantidadeProduzida;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProduto")
    private Produto produto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idItemPedido")
    private ItemPedido itemPedido;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idFichaTecnica", nullable = true,
            foreignKey = @ForeignKey(name = "fk_producao_ficha_tecnica"))
    private FichaTecnica fichaTecnica;

    public FichaTecnica getFichaTecnica() { return fichaTecnica; }
    public void setFichaTecnica(FichaTecnica fichaTecnica) { this.fichaTecnica = fichaTecnica; }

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

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public ItemPedido getItemPedido() {
        return itemPedido;
    }

    public void setItemPedido(ItemPedido itemPedido) {
        this.itemPedido = itemPedido;
    }

}
