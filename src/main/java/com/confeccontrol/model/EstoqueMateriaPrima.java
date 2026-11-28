package com.confeccontrol.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import jakarta.persistence.*;

@Entity
@Table(
        name = "estoque_materia_prima",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_estoque_materia_prima_idMateriaPrima",
                columnNames = "idMateriaPrima"),
        check = @CheckConstraint(name = "chk_estoque_materia_prima_quantidade",
                constraint = "quantidadeDisponivel >= 0"))
public class EstoqueMateriaPrima {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEstoqueMateriaPrima")
    private Integer idEstoqueMateriaPrima;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idMateriaPrima", nullable = false)
    private MateriaPrima materiaPrima;

    @Column(name = "quantidadeDisponivel", precision = 19, scale = 3, nullable = false)
    private BigDecimal quantidadeDisponivel = new BigDecimal("0.000");

    public Integer getIdEstoqueMateriaPrima() {
        return idEstoqueMateriaPrima;
    }

    public void setIdEstoqueMateriaPrima(Integer idEstoqueMateriaPrima) {
        this.idEstoqueMateriaPrima = idEstoqueMateriaPrima;
    }

    public MateriaPrima getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrima materiaPrima) {
        this.materiaPrima = materiaPrima;
    }

    public BigDecimal getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(BigDecimal quantidadeDisponivel) {
        if (quantidadeDisponivel == null || quantidadeDisponivel.signum() < 0) {
            throw new IllegalArgumentException("A quantidade disponível deve ser maior ou igual a zero.");
        }
        BigDecimal quantidade;
        try {
            quantidade = quantidadeDisponivel.setScale(3, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "A quantidade disponível deve possuir no máximo 3 casas decimais.", exception);
        }
        if (quantidade.precision() > 19) {
            throw new IllegalArgumentException(
                    "A quantidade disponível deve possuir no máximo 16 dígitos inteiros.");
        }
        this.quantidadeDisponivel = quantidade;
    }
}
