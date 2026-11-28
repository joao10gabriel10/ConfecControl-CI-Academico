package com.confeccontrol.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.confeccontrol.model.StatusProducaoServico;

public class ProducaoServicoResponseDTO {


    private Integer ordemExecucao;
    public Integer getOrdemExecucao() { return ordemExecucao; }
    public void setOrdemExecucao(Integer value) { this.ordemExecucao = value; }

    private StatusProducaoServico statusOperacional;
    public StatusProducaoServico getStatusOperacional() { return statusOperacional; }
    public void setStatusOperacional(StatusProducaoServico value) { this.statusOperacional = value; }

    private SetorResponseDTO setor;
    public SetorResponseDTO getSetor() { return setor; }
    public void setSetor(SetorResponseDTO value) { this.setor = value; }

    private String nomeServicoSnapshot;
    public String getNomeServicoSnapshot() { return nomeServicoSnapshot; }
    public void setNomeServicoSnapshot(String value) { this.nomeServicoSnapshot = value; }

    private String nomeSetorSnapshot;
    public String getNomeSetorSnapshot() { return nomeSetorSnapshot; }
    public void setNomeSetorSnapshot(String value) { this.nomeSetorSnapshot = value; }

    private LocalDateTime dataHoraInicio;
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime value) { this.dataHoraInicio = value; }

    private LocalDateTime dataHoraFim;
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime value) { this.dataHoraFim = value; }

    private Integer quantidadeRecebida;
    public Integer getQuantidadeRecebida() { return quantidadeRecebida; }
    public void setQuantidadeRecebida(Integer value) { this.quantidadeRecebida = value; }

    private Integer quantidadeProcessada;
    public Integer getQuantidadeProcessada() { return quantidadeProcessada; }
    public void setQuantidadeProcessada(Integer value) { this.quantidadeProcessada = value; }

    private Integer quantidadePerdida;
    public Integer getQuantidadePerdida() { return quantidadePerdida; }
    public void setQuantidadePerdida(Integer value) { this.quantidadePerdida = value; }

    private String observacao;
    public String getObservacao() { return observacao; }
    public void setObservacao(String value) { this.observacao = value; }

    private UsuarioResumo usuarioInicio;
    public UsuarioResumo getUsuarioInicio() { return usuarioInicio; }
    public void setUsuarioInicio(UsuarioResumo value) { this.usuarioInicio = value; }

    private FuncionarioResumo funcionarioInicio;
    public FuncionarioResumo getFuncionarioInicio() { return funcionarioInicio; }
    public void setFuncionarioInicio(FuncionarioResumo value) { this.funcionarioInicio = value; }

    private UsuarioResumo usuarioConclusao;
    public UsuarioResumo getUsuarioConclusao() { return usuarioConclusao; }
    public void setUsuarioConclusao(UsuarioResumo value) { this.usuarioConclusao = value; }

    private FuncionarioResumo funcionarioConclusao;
    public FuncionarioResumo getFuncionarioConclusao() { return funcionarioConclusao; }
    public void setFuncionarioConclusao(FuncionarioResumo value) { this.funcionarioConclusao = value; }

    public record UsuarioResumo(Long idUsuario, String nome) {}
    public record FuncionarioResumo(Long idFuncionario, String nome) {}
    private Integer quantidadeAprovada;
    public Integer getQuantidadeAprovada() { return quantidadeAprovada; }
    public void setQuantidadeAprovada(Integer value) { quantidadeAprovada = value; }

    private Integer idProducaoServico;
    private ProducaoResponseDTO producao;
    private ServicoResponseDTO servico;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String status;

    public ProducaoServicoResponseDTO() {
    }

    public ProducaoServicoResponseDTO(
            Integer idProducaoServico,
            ProducaoResponseDTO producao,
            ServicoResponseDTO servico,
            LocalDate dataInicio,
            LocalDate dataFim,
            String status) {

        this.idProducaoServico = idProducaoServico;
        this.producao = producao;
        this.servico = servico;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.status = status;
    }

    public Integer getIdProducaoServico() {
        return idProducaoServico;
    }

    public void setIdProducaoServico(Integer idProducaoServico) {
        this.idProducaoServico = idProducaoServico;
    }

    public ProducaoResponseDTO getProducao() {
        return producao;
    }

    public void setProducao(ProducaoResponseDTO producao) {
        this.producao = producao;
    }

    public ServicoResponseDTO getServico() {
        return servico;
    }

    public void setServico(ServicoResponseDTO servico) {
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
