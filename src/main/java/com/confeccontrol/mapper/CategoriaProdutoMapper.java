package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.CategoriaProdutoRequestDTO;
import com.confeccontrol.dto.response.CategoriaProdutoResponseDTO;
import com.confeccontrol.model.CategoriaProduto;

@Component
public class CategoriaProdutoMapper {

    public CategoriaProduto toEntity(CategoriaProdutoRequestDTO dto) {
        CategoriaProduto categoria = new CategoriaProduto();
        categoria.setNome(dto.getNome());
        return categoria;
    }

    public void updateEntity(
            CategoriaProduto categoria,
            CategoriaProdutoRequestDTO dto) {
        categoria.setNome(dto.getNome());
    }

    public CategoriaProdutoResponseDTO toResponse(CategoriaProduto categoria) {
        return new CategoriaProdutoResponseDTO(
                categoria.getIdCategoria(),
                categoria.getNome());
    }
}