package com.confeccontrol.model;

//import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "estoque_produto",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_estoque_produto_idProduto",
                columnNames = "idProduto"),
        check = @jakarta.persistence.CheckConstraint(name = "chk_estoque_produto_quantidade",
                constraint = "quantidadeDisponivel >= 0"))

public class EstoqueProduto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEstoque")
    private Integer idEstoque;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProduto", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_estoque_produto_produto"))
    private Produto produto;

    @Column(name = "quantidadeDisponivel", nullable = false)
    private Integer quantidadeDisponivel;

    public Integer getIdEstoque(){
        return idEstoque;
    }

    public void setIdEstoque(Integer idEstoque){
        this.idEstoque = idEstoque;
    }

    public Produto getProduto(){
        return produto;
    }

    public void setProduto(Produto produto){
        this.produto = produto;
    }

    public Integer getQuantidadeDisponivel(){
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(Integer quantidadeDisponivel){
        this.quantidadeDisponivel = quantidadeDisponivel;
        
    }

}
