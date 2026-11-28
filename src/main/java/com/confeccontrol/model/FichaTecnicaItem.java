package com.confeccontrol.model;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "ficha_tecnica_item",
        uniqueConstraints = @UniqueConstraint(name = "uk_ficha_tecnica_item_ficha_materia",
                columnNames = {"idFichaTecnica", "idMateriaPrima"}),
        check = @CheckConstraint(name = "chk_ficha_tecnica_item_quantidade",
                constraint = "quantidadeNecessaria > 0"))
public class FichaTecnicaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFichaTecnicaItem")
    private Integer idFichaTecnicaItem;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idFichaTecnica", nullable = false)
    private FichaTecnica fichaTecnica;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idMateriaPrima", nullable = false)
    private MateriaPrima materiaPrima;

    @Column(name = "quantidadeNecessaria", precision = 19, scale = 3, nullable = false)
    private BigDecimal quantidadeNecessaria;

    public FichaTecnicaItem() {
    }

    public Integer getIdFichaTecnicaItem() {
        return idFichaTecnicaItem;
    }

    public void setIdFichaTecnicaItem(Integer idFichaTecnicaItem) {
        this.idFichaTecnicaItem = idFichaTecnicaItem;
    }

    public FichaTecnica getFichaTecnica() {
        return fichaTecnica;
    }

    public void setFichaTecnica(FichaTecnica fichaTecnica) {
        this.fichaTecnica = fichaTecnica;
    }

    public MateriaPrima getMateriaPrima() {
        return materiaPrima;
    }

    public void setMateriaPrima(MateriaPrima materiaPrima) {
        this.materiaPrima = materiaPrima;
    }

    public BigDecimal getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public void setQuantidadeNecessaria(BigDecimal quantidadeNecessaria) {
        this.quantidadeNecessaria = quantidadeNecessaria;
    }

}
