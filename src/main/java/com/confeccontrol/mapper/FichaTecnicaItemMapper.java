package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.FichaTecnicaItemRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaItemResponseDTO;
import com.confeccontrol.model.*;

@Component
public class FichaTecnicaItemMapper {

    private final MateriaPrimaMapper materiaPrimaMapper;

    public FichaTecnicaItemMapper(MateriaPrimaMapper mapper) {
        this.materiaPrimaMapper = mapper;
    }

    public FichaTecnicaItem toEntity(FichaTecnicaItemRequestDTO dto, FichaTecnica fichaTecnica, MateriaPrima materiaPrima) {
        FichaTecnicaItem entity = new FichaTecnicaItem();
        updateEntity(entity, dto, fichaTecnica, materiaPrima);
        return entity;
    }

    public void updateEntity(FichaTecnicaItem entity, FichaTecnicaItemRequestDTO dto, FichaTecnica fichaTecnica, MateriaPrima materiaPrima) {
        entity.setFichaTecnica(fichaTecnica);
        entity.setMateriaPrima(materiaPrima);
        entity.setQuantidadeNecessaria(dto.getQuantidadeNecessaria());
    }

    public FichaTecnicaItemResponseDTO toResponse(FichaTecnicaItem entity) {
        return new FichaTecnicaItemResponseDTO(
                entity.getIdFichaTecnicaItem(),
                entity.getFichaTecnica().getIdFichaTecnica(),
                materiaPrimaMapper.toResponse(entity.getMateriaPrima()),
                entity.getQuantidadeNecessaria());
    }
}
