package com.confeccontrol.model;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "materia_prima", check = @CheckConstraint(
        name = "chk_materia_prima_estoque_minimo", constraint = "estoqueMinimo >= 0"))
public class MateriaPrima {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMateriaPrima")
    private Integer idMateriaPrima;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "unidadeMedida", nullable = false)
    private String unidadeMedida;

    @Column(name = "estoqueMinimo", precision = 19, scale = 3, nullable = false)
    private BigDecimal estoqueMinimo;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    public MateriaPrima() {
    }

    public Integer getIdMateriaPrima() {
        return idMateriaPrima;
    }

    public void setIdMateriaPrima(Integer idMateriaPrima) {
        this.idMateriaPrima = idMateriaPrima;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

}
