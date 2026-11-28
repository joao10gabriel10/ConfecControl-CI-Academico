package com.confeccontrol.dto.response;

import com.confeccontrol.model.TipoUsuario;

public class LoginResponseDTO {

    private Long idUsuario;
    private String nome;
    private String login;
    private TipoUsuario tipo;
    private Boolean ativo;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(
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
