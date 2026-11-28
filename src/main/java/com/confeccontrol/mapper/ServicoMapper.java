package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ServicoRequestDTO;
import com.confeccontrol.dto.response.ServicoResponseDTO;
import com.confeccontrol.model.Servico;
import com.confeccontrol.model.Setor;
import com.confeccontrol.dto.response.SetorResponseDTO;

@Component
public class ServicoMapper {

    public Servico toEntity(ServicoRequestDTO dto, Setor setor) {
        Servico servico = new Servico();

        servico.setNomeServico(dto.getNomeServico());
        servico.setDescricao(dto.getDescricao());
        servico.setOrdem(dto.getOrdem());
        servico.setSetor(setor);

        return servico;
    }

    public void updateEntity(
            Servico servico,
            ServicoRequestDTO dto, Setor setor) {

        servico.setNomeServico(dto.getNomeServico());
        servico.setDescricao(dto.getDescricao());
        servico.setOrdem(dto.getOrdem());
        servico.setSetor(setor);
    }

    public ServicoResponseDTO toResponse(Servico servico) {
        ServicoResponseDTO resposta = new ServicoResponseDTO(
                servico.getIdServico(),
                servico.getNomeServico(),
                servico.getDescricao(),
                servico.getOrdem());
        resposta.setAtivo(servico.getAtivo());
        Setor setor = servico.getSetor();
        if (setor != null) {
            resposta.setSetor(new SetorResponseDTO(setor.getIdSetor(), setor.getNome(),
                    setor.getDescricao(), setor.getAtivo()));
        }
        return resposta;
    }
}
