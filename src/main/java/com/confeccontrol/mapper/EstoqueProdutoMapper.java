package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.response.EstoqueProdutoResponseDTO;
import com.confeccontrol.model.EstoqueProduto;

@Component
public class EstoqueProdutoMapper {

    private final ProdutoMapper produtoMapper;

    public EstoqueProdutoMapper(ProdutoMapper produtoMapper) {
        this.produtoMapper = produtoMapper;
    }

    public EstoqueProdutoResponseDTO toResponse(
            EstoqueProduto estoque) {

        return new EstoqueProdutoResponseDTO(
                estoque.getIdEstoque(),
                produtoMapper.toResponse(estoque.getProduto()),
                estoque.getQuantidadeDisponivel());
    }
}
