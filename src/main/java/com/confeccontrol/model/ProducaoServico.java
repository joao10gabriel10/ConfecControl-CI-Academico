package com.confeccontrol.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "producao_servico", uniqueConstraints = @UniqueConstraint(
        name = "uk_etapa_producao_ordem", columnNames = {"idProducao", "ordemExecucao"}),
        check = {
            @CheckConstraint(name = "ck_etapa_ordem", constraint = "ordemExecucao IS NULL OR ordemExecucao > 0"),
            @CheckConstraint(name = "ck_etapa_quantidades", constraint =
                    "(quantidadeRecebida IS NULL OR quantidadeRecebida >= 0) AND "
                    + "(quantidadeProcessada IS NULL OR quantidadeProcessada >= 0) AND "
                    + "(quantidadePerdida IS NULL OR quantidadePerdida >= 0) AND "
                    + "(quantidadePerdida IS NULL OR (quantidadeProcessada IS NOT NULL AND quantidadePerdida <= quantidadeProcessada))")
        })
public class ProducaoServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProducaoServico")
    private Integer idProducaoServico;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idProducao")
    private Producao producao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idServico")
    private Servico servico;

    @Column(name = "dataInicio")
    private LocalDate dataInicio;

    @Column(name = "dataFim")
    private LocalDate dataFim;

    @Column(name = "status")
    private String status;

    @Positive
    private Integer ordemExecucao;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.VARCHAR)
    @Column(name = "statusOperacional", length = 20)
    private StatusProducaoServico statusOperacional;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idSetor", foreignKey = @ForeignKey(name = "fk_etapa_setor"))
    private Setor setor;

    @Size(max = 100)
    @Column(length = 100)
    private String nomeServicoSnapshot;

    @Size(max = 100)
    @Column(length = 100)
    private String nomeSetorSnapshot;

    private LocalDateTime dataHoraInicio;

    private LocalDateTime dataHoraFim;

    @PositiveOrZero
    private Integer quantidadeRecebida;

    @PositiveOrZero
    private Integer quantidadeProcessada;

    @PositiveOrZero
    private Integer quantidadePerdida;

    @Size(max = 1000)
    @Column(length = 1000)
    private String observacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuarioInicio", foreignKey = @ForeignKey(name = "fk_etapa_usuario_inicio"))
    private Usuario usuarioInicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idFuncionarioInicio", foreignKey = @ForeignKey(name = "fk_etapa_funcionario_inicio"))
    private Funcionario funcionarioInicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuarioConclusao", foreignKey = @ForeignKey(name = "fk_etapa_usuario_conclusao"))
    private Usuario usuarioConclusao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idFuncionarioConclusao", foreignKey = @ForeignKey(name = "fk_etapa_funcionario_conclusao"))
    private Funcionario funcionarioConclusao;

    public Integer getOrdemExecucao() { return ordemExecucao; }
    public void setOrdemExecucao(Integer value) { this.ordemExecucao = value; }

    public StatusProducaoServico getStatusOperacional() { return statusOperacional; }
    public void setStatusOperacional(StatusProducaoServico value) { this.statusOperacional = value; }

    public Setor getSetor() { return setor; }
    public void setSetor(Setor value) { this.setor = value; }

    public String getNomeServicoSnapshot() { return nomeServicoSnapshot; }
    public void setNomeServicoSnapshot(String value) { this.nomeServicoSnapshot = value; }

    public String getNomeSetorSnapshot() { return nomeSetorSnapshot; }
    public void setNomeSetorSnapshot(String value) { this.nomeSetorSnapshot = value; }

    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime value) { this.dataHoraInicio = value; }

    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime value) { this.dataHoraFim = value; }

    public Integer getQuantidadeRecebida() { return quantidadeRecebida; }
    public void setQuantidadeRecebida(Integer value) { this.quantidadeRecebida = value; }

    public Integer getQuantidadeProcessada() { return quantidadeProcessada; }
    public void setQuantidadeProcessada(Integer value) { this.quantidadeProcessada = value; }

    public Integer getQuantidadePerdida() { return quantidadePerdida; }
    public void setQuantidadePerdida(Integer value) { this.quantidadePerdida = value; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String value) { this.observacao = value; }

    public Usuario getUsuarioInicio() { return usuarioInicio; }
    public void setUsuarioInicio(Usuario value) { this.usuarioInicio = value; }

    public Funcionario getFuncionarioInicio() { return funcionarioInicio; }
    public void setFuncionarioInicio(Funcionario value) { this.funcionarioInicio = value; }

    public Usuario getUsuarioConclusao() { return usuarioConclusao; }
    public void setUsuarioConclusao(Usuario value) { this.usuarioConclusao = value; }

    public Funcionario getFuncionarioConclusao() { return funcionarioConclusao; }
    public void setFuncionarioConclusao(Funcionario value) { this.funcionarioConclusao = value; }

    /** Sem dados completos, a quantidade aprovada permanece desconhecida. */
    @Transient
    public Integer getQuantidadeAprovada() {
        return quantidadeProcessada == null || quantidadePerdida == null
                ? null : quantidadeProcessada - quantidadePerdida;
    }

    @jakarta.validation.constraints.AssertTrue(message = "A perda exige quantidade processada e não pode superá-la.")
    @Transient
    public boolean isPerdaValida() {
        return quantidadePerdida == null || (quantidadeProcessada != null
                && quantidadePerdida <= quantidadeProcessada);
    }
    public Integer getIdProducaoServico() {
        return idProducaoServico;
    }

    public void setIdProducaoServico(Integer idProducaoServico) {
        this.idProducaoServico = idProducaoServico;
    }

    public Producao getProducao() {
        return producao;
    }

    public void setProducao(Producao producao) {
        this.producao = producao;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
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
}
