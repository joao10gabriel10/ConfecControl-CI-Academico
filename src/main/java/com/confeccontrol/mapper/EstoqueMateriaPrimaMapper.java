package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.response.EstoqueMateriaPrimaResponseDTO;
import com.confeccontrol.model.EstoqueMateriaPrima;

@Component
public class EstoqueMateriaPrimaMapper {

    private final MateriaPrimaMapper materiaPrimaMapper;

    public EstoqueMateriaPrimaMapper(MateriaPrimaMapper materiaPrimaMapper) {
        this.materiaPrimaMapper = materiaPrimaMapper;
    }

    public EstoqueMateriaPrimaResponseDTO toResponse(EstoqueMateriaPrima entity) {
        return new EstoqueMateriaPrimaResponseDTO(
                entity.getIdEstoqueMateriaPrima(),
                materiaPrimaMapper.toResponse(entity.getMateriaPrima()),
                entity.getQuantidadeDisponivel());
    }
}
