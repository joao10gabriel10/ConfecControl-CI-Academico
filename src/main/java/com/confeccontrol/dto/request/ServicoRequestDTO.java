package com.confeccontrol.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ServicoRequestDTO {

    @NotBlank(message = "O nome do serviço é obrigatório.")
    @Size(max = 100, message = "O nome do serviço deve ter no máximo 100 caracteres.")
    private String nomeServico;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    private String descricao;

    @NotNull(message = "A ordem do serviço é obrigatória.")
    @Positive(message = "A ordem do serviço deve ser maior que zero.")
    private Integer ordem;

    @NotNull(message = "O setor é obrigatório.")
    @Positive(message = "O identificador do setor deve ser maior que zero.")
    private Integer idSetor;

    public Integer getIdSetor() { return idSetor; }
    public void setIdSetor(Integer idSetor) { this.idSetor = idSetor; }

    public ServicoRequestDTO() {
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
