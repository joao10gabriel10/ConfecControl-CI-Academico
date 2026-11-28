package com.confeccontrol.dto.response;

import com.confeccontrol.model.TipoUsuario;

public class UsuarioResponseDTO {

    public record FuncionarioResumo(Long idFuncionario, String nome) {}
    private FuncionarioResumo funcionario;
    public FuncionarioResumo getFuncionario() { return funcionario; }
    public void setFuncionario(FuncionarioResumo funcionario) { this.funcionario = funcionario; }

    private Long idUsuario;
    private String nome;
    private String login;
    private TipoUsuario tipo;
    private Boolean ativo;

    public UsuarioResponseDTO() {
    }

    public UsuarioResponseDTO(
            Long idUsuario,
            String nome,
            String login,
            TipoUsuario tipo, Boolean ativo) {

        this.ativo = ativo;
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.login = login;
        this.tipo = tipo;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
    }
    public Boolean getAtivo() { return ativo; }

    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
