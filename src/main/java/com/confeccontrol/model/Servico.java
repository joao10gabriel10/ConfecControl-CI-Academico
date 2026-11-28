package com.confeccontrol.model;

import jakarta.persistence.*;

@Entity
// Evita que uma edição cadastral grave uma situação antiga lida antes de outro comando.
@org.hibernate.annotations.DynamicUpdate
@Table(name = "servico")
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idServico")
    private Integer idServico;

    @Column(name = "nomeServico")
    private String nomeServico;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "ordem")
    private Integer ordem;

    @Column(name = "ativo", nullable = false)
    @org.hibernate.annotations.ColumnDefault("1")
    private Boolean ativo = true;

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    // Nulo somente para compatibilidade com serviços anteriores ao cadastro de setores.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idSetor", nullable = true,
            foreignKey = @ForeignKey(name = "fk_servico_setor"))
    private Setor setor;

    public Setor getSetor() { return setor; }
    public void setSetor(Setor setor) { this.setor = setor; }

    public Integer getIdServico() {
        return idServico;
    }

    public void setIdServico(Integer idServico) {
        this.idServico = idServico;
    }

    public String getNomeServico() {
        return nomeServico;
    }

    public void setNomeServico(String nomeServico) {
        this.nomeServico = nomeServico;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getOrdem() {
        return ordem;
    }

    public void setOrdem(Integer ordem) {
        this.ordem = ordem;
    }
}
