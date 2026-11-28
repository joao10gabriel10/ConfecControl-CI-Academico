package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ProdutoRequestDTO;
import com.confeccontrol.dto.response.CategoriaProdutoResponseDTO;
import com.confeccontrol.dto.response.ProdutoResponseDTO;
import com.confeccontrol.model.CategoriaProduto;
import com.confeccontrol.model.Produto;

@Component
public class ProdutoMapper {

    public Produto toEntity(
            ProdutoRequestDTO dto,
            CategoriaProduto categoria) {

        Produto produto = new Produto();

        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setCategoria(categoria);

        return produto;
    }

    public void updateEntity(
            Produto produto,
            ProdutoRequestDTO dto,
            CategoriaProduto categoria) {

        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setCategoria(categoria);
    }

    public ProdutoResponseDTO toResponse(Produto produto) {

        CategoriaProdutoResponseDTO categoriaResponse = toCategoriaResponse(produto.getCategoria());

        return new ProdutoResponseDTO(
                produto.getIdProduto(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                categoriaResponse);
    }

    private CategoriaProdutoResponseDTO toCategoriaResponse(
            CategoriaProduto categoria) {

        if (categoria == null) {
            return null;
        }

        return new CategoriaProdutoResponseDTO(
                categoria.getIdCategoria(),
                categoria.getNome());
    }
}