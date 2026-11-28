package com.confeccontrol.dto.response;

public class ServicoResponseDTO {

    private Integer idServico;
    private String nomeServico;
    private String descricao;
    private Integer ordem;
    private Boolean ativo;

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    private SetorResponseDTO setor;

    public SetorResponseDTO getSetor() { return setor; }
    public void setSetor(SetorResponseDTO setor) { this.setor = setor; }

    public ServicoResponseDTO() {
    }

    public ServicoResponseDTO(
            Integer idServico,
            String nomeServico,
            String descricao,
            Integer ordem) {

        this.idServico = idServico;
        this.nomeServico = nomeServico;
        this.descricao = descricao;
        this.ordem = ordem;
    }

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
