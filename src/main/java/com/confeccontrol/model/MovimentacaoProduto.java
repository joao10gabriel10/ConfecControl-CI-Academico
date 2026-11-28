package com.confeccontrol.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "movimentacao_produto",
        uniqueConstraints = @UniqueConstraint(name = "uk_mov_produto_producao_origem",
                columnNames = {"idProducao", "origem"}),
        indexes = @Index(name = "ix_mov_produto_produto", columnList = "idProduto"),
        check = {
            @CheckConstraint(name = "chk_mov_produto_quantidade", constraint = "quantidade > 0"),
            @CheckConstraint(name = "chk_mov_produto_origem_tipo", constraint =
                    "origem = 'FINALIZACAO_PRODUCAO' AND tipoMovimentacao = 'ENTRADA'")
        })
public class MovimentacaoProduto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMovimentacaoProduto")
    private Integer idMovimentacaoProduto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idProduto", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mov_produto_produto"))
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idProducao", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mov_produto_producao"))
    private Producao producao;

    @Column(name = "origem", nullable = false, length = 32)
    private String origem;
    @Column(name = "tipoMovimentacao", nullable = false, length = 10)
    private String tipoMovimentacao;
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;
    @Column(name = "dataMovimentacao", nullable = false)
    private LocalDate dataMovimentacao;
    @Column(name = "dataRegistro", nullable = false)
    private LocalDateTime dataRegistro;

    public Integer getIdMovimentacaoProduto() { return idMovimentacaoProduto; }
    public void setIdMovimentacaoProduto(Integer id) { this.idMovimentacaoProduto = id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public Producao getProducao() { return producao; }
    public void setProducao(Producao producao) { this.producao = producao; }
    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }
    public String getTipoMovimentacao() { return tipoMovimentacao; }
    public void setTipoMovimentacao(String tipo) { this.tipoMovimentacao = tipo; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public LocalDate getDataMovimentacao() { return dataMovimentacao; }
    public void setDataMovimentacao(LocalDate data) { this.dataMovimentacao = data; }
    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public void setDataRegistro(LocalDateTime data) { this.dataRegistro = data; }
}
