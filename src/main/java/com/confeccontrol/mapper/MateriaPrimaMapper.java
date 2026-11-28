package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.MateriaPrimaRequestDTO;
import com.confeccontrol.dto.response.MateriaPrimaResponseDTO;
import com.confeccontrol.model.MateriaPrima;

@Component
public class MateriaPrimaMapper {

    public MateriaPrima toEntity(MateriaPrimaRequestDTO dto) {
        MateriaPrima entity = new MateriaPrima();
        updateEntity(entity, dto);
        return entity;
    }

    public void updateEntity(MateriaPrima entity, MateriaPrimaRequestDTO dto) {
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());
        entity.setUnidadeMedida(dto.getUnidadeMedida());
        entity.setEstoqueMinimo(dto.getEstoqueMinimo());
        entity.setAtivo(dto.getAtivo());
    }

    public MateriaPrimaResponseDTO toResponse(MateriaPrima entity) {
        return new MateriaPrimaResponseDTO(
                entity.getIdMateriaPrima(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getUnidadeMedida(),
                entity.getEstoqueMinimo(),
                entity.getAtivo());
    }
}
