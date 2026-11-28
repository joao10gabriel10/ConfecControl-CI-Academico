package com.confeccontrol.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "movimentacao_materia_prima",
        uniqueConstraints = @UniqueConstraint(name = "uk_mov_mp_producao_materia_origem",
                columnNames = {"idProducao", "idMateriaPrima", "origem"}), check = {
        @CheckConstraint(name = "chk_mov_mp_origem_snapshot", constraint =
                "(origem = 'MANUAL' AND idProducao IS NULL AND quantidadeNecessariaSnapshot IS NULL AND unidadeMedidaSnapshot IS NULL) OR "
                + "(origem = 'CONSUMO_PRODUCAO' AND tipo = 'SAIDA' AND idProducao IS NOT NULL "
                + "AND quantidadeNecessariaSnapshot IS NOT NULL AND quantidadeNecessariaSnapshot > 0 "
                + "AND unidadeMedidaSnapshot IS NOT NULL AND unidadeMedidaSnapshot IN ('UNIDADE','METRO','QUILO','LITRO'))"),
        @CheckConstraint(name = "chk_movimentacao_mp_quantidade", constraint = "quantidade > 0"),
        @CheckConstraint(name = "chk_movimentacao_mp_tipo", constraint = "tipo IN ('ENTRADA','SAIDA')")
})
public class MovimentacaoMateriaPrima {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMovimentacaoMateriaPrima")
    private Integer idMovimentacaoMateriaPrima;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idMateriaPrima", nullable = false)
    private MateriaPrima materiaPrima;

    @Column(name = "tipo", nullable = false)
    private String tipo;

    @Column(name = "quantidade", precision = 19, scale = 3, nullable = false)
    private BigDecimal quantidade;

    @Column(name = "dataMovimentacao", nullable = false)
    private LocalDateTime dataMovimentacao;

    @Column(name = "observacao")
    private String observacao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProducao", nullable = true,
            foreignKey = @ForeignKey(name = "fk_movimentacao_mp_producao"))
    private Producao producao;

    @Column(name = "origem", nullable = false, length = 32)
    private String origem;

    @Column(name = "quantidadeNecessariaSnapshot", precision = 19, scale = 3)
    private BigDecimal quantidadeNecessariaSnapshot;

    @Column(name = "unidadeMedidaSnapshot", length = 255)
    private String unidadeMedidaSnapshot;

    public Producao getProducao() { return producao; }
    public void setProducao(Producao valor) { this.producao = valor; }
    public String getOrigem() { return origem; }
    public void setOrigem(String valor) { this.origem = valor; }
    public BigDecimal getQuantidadeNecessariaSnapshot() { return quantidadeNecessariaSnapshot; }
    public void setQuantidadeNecessariaSnapshot(BigDecimal valor) { this.quantidadeNecessariaSnapshot = valor; }
    public String getUnidadeMedidaSnapshot() { return unidadeMedidaSnapshot; }
    public void setUnidadeMedidaSnapshot(String valor) { this.unidadeMedidaSnapshot = valor; }

    public MovimentacaoMateriaPrima() {
    }

    public Integer getIdMovimentacaoMateriaPrima() {
        return idMovimentacaoMateriaPrima;
    }

    public void setIdMovimentacaoMateriaPrima(Integer idMovimentacaoMateriaPrima) {
        this.idMovimentacaoMateriaPrima = idMovimentacaoMateriaPrima;
    }

    public MateriaPrima getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrima materiaPrima) {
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
