package com.confeccontrol.model;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "ficha_tecnica",
        uniqueConstraints = @UniqueConstraint(name = "uk_ficha_tecnica_produto_versao",
                columnNames = {"idProduto", "versao"}),
        check = @CheckConstraint(name = "chk_ficha_tecnica_versao", constraint = "versao > 0"))
public class FichaTecnica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFichaTecnica")
    private Integer idFichaTecnica;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProduto", nullable = false)
    private Produto produto;

    @Column(name = "versao", nullable = false)
    private Integer versao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    @Column(name = "dataCriacao", nullable = false)
    private LocalDate dataCriacao;

    public FichaTecnica() {
    }

    public Integer getIdFichaTecnica() {
        return idFichaTecnica;
    }

    public void setIdFichaTecnica(Integer idFichaTecnica) {
        this.idFichaTecnica = idFichaTecnica;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Integer getVersao() {
        return versao;
    }

    public void setVersao(Integer versao) {
        this.versao = versao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

}
