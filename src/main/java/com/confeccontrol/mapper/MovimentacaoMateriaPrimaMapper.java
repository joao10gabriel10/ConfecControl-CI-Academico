package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.response.MovimentacaoMateriaPrimaResponseDTO;
import com.confeccontrol.model.MovimentacaoMateriaPrima;

@Component
public class MovimentacaoMateriaPrimaMapper {

    private final MateriaPrimaMapper materiaPrimaMapper;

    public MovimentacaoMateriaPrimaMapper(MateriaPrimaMapper materiaPrimaMapper) {
        this.materiaPrimaMapper = materiaPrimaMapper;
    }

    public MovimentacaoMateriaPrimaResponseDTO toResponse(MovimentacaoMateriaPrima entity) {
        MovimentacaoMateriaPrimaResponseDTO resposta = new MovimentacaoMateriaPrimaResponseDTO(
                entity.getIdMovimentacaoMateriaPrima(),
                materiaPrimaMapper.toResponse(entity.getMateriaPrima()),
                entity.getTipo(), entity.getQuantidade(),
                entity.getDataMovimentacao(), entity.getObservacao());
        resposta.setOrigem(entity.getOrigem());
        resposta.setIdProducao(entity.getProducao() == null ? null : entity.getProducao().getIdProducao());
        resposta.setQuantidadeNecessariaSnapshot(entity.getQuantidadeNecessariaSnapshot());
        resposta.setUnidadeMedidaSnapshot(entity.getUnidadeMedidaSnapshot());
        return resposta;
    }
}
