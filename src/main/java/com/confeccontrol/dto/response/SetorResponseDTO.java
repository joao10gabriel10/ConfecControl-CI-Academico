package com.confeccontrol.dto.response;

public class SetorResponseDTO {

    private Integer idSetor;
    private String nome;
    private String descricao;
    private Boolean ativo;

    public SetorResponseDTO() { }

    public SetorResponseDTO(Integer idSetor, String nome, String descricao, Boolean ativo) {
        this.idSetor = idSetor;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
    }

    public Integer getIdSetor() { return idSetor; }
    public void setIdSetor(Integer idSetor) { this.idSetor = idSetor; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
