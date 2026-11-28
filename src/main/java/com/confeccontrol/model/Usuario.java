package com.confeccontrol.model;

import com.confeccontrol.model.TipoUsuario;

import jakarta.persistence.*;

@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "usuario", uniqueConstraints = @UniqueConstraint(name = "uk_usuario_funcionario", columnNames = "idFuncionario"),
        check = @CheckConstraint(name = "ck_usuario_versao_seguranca", constraint = "versaoSeguranca >= 0"))
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    private String nome;

    @Column(unique = true)
    private String login;

    private String senha;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.VARCHAR)
    @Column(nullable = false)
    private TipoUsuario tipo;

    @Column(nullable = false)
    private Boolean ativo = true;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "idFuncionario", nullable = true, unique = true,
            foreignKey = @ForeignKey(name = "fk_usuario_funcionario"))
    private Funcionario funcionario;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("0")
    private long versaoSeguranca = 0;

    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }
    public long getVersaoSeguranca() { return versaoSeguranca; }

    public void incrementarVersaoSeguranca() {
        if (versaoSeguranca == Long.MAX_VALUE) {
            throw new com.confeccontrol.exception.BusinessException("Limite da versão de segurança atingido.");
        }
        versaoSeguranca = Math.addExact(versaoSeguranca, 1);
    }

    public Usuario() {
    }

    public Usuario(Long idUsuario, String nome, String login, String senha, TipoUsuario tipo) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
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

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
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
