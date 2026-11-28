package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.SetorRequestDTO;
import com.confeccontrol.dto.response.SetorResponseDTO;
import com.confeccontrol.model.Setor;

@Component
public class SetorMapper {

    public Setor toEntity(SetorRequestDTO dto) {
        Setor setor = new Setor();
        updateEntity(setor, dto);
        return setor;
    }

    public void updateEntity(Setor setor, SetorRequestDTO dto) {
        setor.setNome(dto.getNome());
        setor.setDescricao(dto.getDescricao());
        setor.setAtivo(dto.getAtivo());
    }

    public SetorResponseDTO toResponse(Setor setor) {
        return new SetorResponseDTO(setor.getIdSetor(), setor.getNome(),
                setor.getDescricao(), setor.getAtivo());
    }
}
