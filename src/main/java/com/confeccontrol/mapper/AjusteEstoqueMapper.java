package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.AjusteEstoqueRequestDTO;
import com.confeccontrol.dto.response.AjusteEstoqueResponseDTO;
import com.confeccontrol.model.AjusteEstoque;
import com.confeccontrol.model.Produto;

@Component
public class AjusteEstoqueMapper {

    private final ProdutoMapper produtoMapper;

    public AjusteEstoqueMapper(ProdutoMapper produtoMapper) {
        this.produtoMapper = produtoMapper;
    }

    public AjusteEstoque toEntity(AjusteEstoqueRequestDTO dto, Produto produto) {
        AjusteEstoque ajuste = new AjusteEstoque();
        ajuste.setProduto(produto);
        ajuste.setTipoMovimentacao(dto.getTipoMovimentacao());
        ajuste.setQuantidade(dto.getQuantidade());
        ajuste.setDataMovimentacao(dto.getDataMovimentacao());
        ajuste.setObservacao(dto.getObservacao());
        return ajuste;
    }

    public AjusteEstoqueResponseDTO toResponse(AjusteEstoque ajuste) {
        return new AjusteEstoqueResponseDTO(
                ajuste.getIdAjuste(),
                produtoMapper.toResponse(ajuste.getProduto()),
                ajuste.getTipoMovimentacao(),
                ajuste.getQuantidade(),
                ajuste.getDataMovimentacao(),
                ajuste.getObservacao());
    }
}
