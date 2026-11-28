package com.confeccontrol.dto.response;

public class CategoriaProdutoResponseDTO {

    private Integer idCategoria;
    private String nome;

    public CategoriaProdutoResponseDTO() {
    }

    public CategoriaProdutoResponseDTO(Integer idCategoria, String nome) {
        this.idCategoria = idCategoria;
        this.nome = nome;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}