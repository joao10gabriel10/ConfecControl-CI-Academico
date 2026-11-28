package com.confeccontrol.dto.request;

import com.confeccontrol.model.TipoFuncionario;
import jakarta.validation.constraints.*;

public class FuncionarioCreateRequestDTO {
    @NotBlank(message = "O nome do funcionário é obrigatório.")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
    private String nome;

    @Size(max = 30, message = "O telefone deve ter no máximo 30 caracteres.")
    private String telefone;

    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    private String email;

    @NotNull(message = "O tipo do funcionário é obrigatório.")
    private TipoFuncionario tipo;

    @NotNull(message = "A situação ativa é obrigatória.")
    private Boolean ativo;

    @NotNull(message = "O setor é obrigatório.")
    @Positive(message = "Informe um identificador de setor válido.")
    private Integer idSetor;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public TipoFuncionario getTipo() { return tipo; }
    public void setTipo(TipoFuncionario tipo) { this.tipo = tipo; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public Integer getIdSetor() { return idSetor; }
    public void setIdSetor(Integer idSetor) { this.idSetor = idSetor; }
}
