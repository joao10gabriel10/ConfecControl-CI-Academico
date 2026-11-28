package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.FichaTecnicaRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaResponseDTO;
import com.confeccontrol.model.*;

@Component
public class FichaTecnicaMapper {

    private final ProdutoMapper produtoMapper;

    public FichaTecnicaMapper(ProdutoMapper mapper) {
        this.produtoMapper = mapper;
    }

    public FichaTecnica toEntity(FichaTecnicaRequestDTO dto, Produto produto) {
        FichaTecnica entity = new FichaTecnica();
        updateEntity(entity, dto, produto);
        return entity;
    }

    public void updateEntity(FichaTecnica entity, FichaTecnicaRequestDTO dto, Produto produto) {
        entity.setProduto(produto);
        entity.setVersao(dto.getVersao());
        entity.setAtivo(dto.getAtivo());
        entity.setDataCriacao(dto.getDataCriacao());
    }

    public FichaTecnicaResponseDTO toResponse(FichaTecnica entity) {
        return new FichaTecnicaResponseDTO(
                entity.getIdFichaTecnica(),
                produtoMapper.toResponse(entity.getProduto()),
                entity.getVersao(),
                entity.getAtivo(),
                entity.getDataCriacao());
    }
}
