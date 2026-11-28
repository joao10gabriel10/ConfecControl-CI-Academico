package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ProducaoServicoRequestDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO;
import com.confeccontrol.model.Producao;
import com.confeccontrol.model.ProducaoServico;
import com.confeccontrol.model.Servico;
import com.confeccontrol.dto.response.SetorResponseDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO.UsuarioResumo;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO.FuncionarioResumo;

@Component
public class ProducaoServicoMapper {

    private final ProducaoMapper producaoMapper;
    private final ServicoMapper servicoMapper;

    public ProducaoServicoMapper(
            ProducaoMapper producaoMapper,
            ServicoMapper servicoMapper) {

        this.producaoMapper = producaoMapper;
        this.servicoMapper = servicoMapper;
    }

    public ProducaoServico toEntity(
            ProducaoServicoRequestDTO dto,
            Producao producao,
            Servico servico) {

        ProducaoServico producaoServico = new ProducaoServico();

        producaoServico.setProducao(producao);
        producaoServico.setServico(servico);
        producaoServico.setDataInicio(dto.getDataInicio());
        producaoServico.setDataFim(dto.getDataFim());
        producaoServico.setStatus(dto.getStatus());

        return producaoServico;
    }

    public void updateEntity(
            ProducaoServico producaoServico,
            ProducaoServicoRequestDTO dto,
            Producao producao,
            Servico servico) {

        producaoServico.setProducao(producao);
        producaoServico.setServico(servico);
        producaoServico.setDataInicio(dto.getDataInicio());
        producaoServico.setDataFim(dto.getDataFim());
        producaoServico.setStatus(dto.getStatus());
    }

    public ProducaoServicoResponseDTO toResponse(
            ProducaoServico producaoServico) {

        ProducaoServicoResponseDTO resposta = new ProducaoServicoResponseDTO(
                producaoServico.getIdProducaoServico(),
                producaoMapper.toResponse(producaoServico.getProducao()),
                servicoMapper.toResponse(producaoServico.getServico()),
                producaoServico.getDataInicio(),
                producaoServico.getDataFim(),
                producaoServico.getStatus());
        resposta.setOrdemExecucao(producaoServico.getOrdemExecucao());
        resposta.setStatusOperacional(producaoServico.getStatusOperacional());
        resposta.setNomeServicoSnapshot(producaoServico.getNomeServicoSnapshot());
        resposta.setNomeSetorSnapshot(producaoServico.getNomeSetorSnapshot());
        resposta.setDataHoraInicio(producaoServico.getDataHoraInicio());
        resposta.setDataHoraFim(producaoServico.getDataHoraFim());
        resposta.setQuantidadeRecebida(producaoServico.getQuantidadeRecebida());
        resposta.setQuantidadeProcessada(producaoServico.getQuantidadeProcessada());
        resposta.setQuantidadePerdida(producaoServico.getQuantidadePerdida());
        resposta.setQuantidadeAprovada(producaoServico.getQuantidadeAprovada());
        resposta.setObservacao(producaoServico.getObservacao());
        var setor = producaoServico.getSetor();
        if (setor != null) resposta.setSetor(new SetorResponseDTO(
                setor.getIdSetor(), setor.getNome(), setor.getDescricao(), setor.getAtivo()));
        var usuarioInicio = producaoServico.getUsuarioInicio();
        if (usuarioInicio != null) resposta.setUsuarioInicio(new UsuarioResumo(usuarioInicio.getIdUsuario(), usuarioInicio.getNome()));
        var usuarioConclusao = producaoServico.getUsuarioConclusao();
        if (usuarioConclusao != null) resposta.setUsuarioConclusao(new UsuarioResumo(usuarioConclusao.getIdUsuario(), usuarioConclusao.getNome()));
        var funcionarioInicio = producaoServico.getFuncionarioInicio();
        if (funcionarioInicio != null) resposta.setFuncionarioInicio(new FuncionarioResumo(funcionarioInicio.getIdFuncionario(), funcionarioInicio.getNome()));
        var funcionarioConclusao = producaoServico.getFuncionarioConclusao();
        if (funcionarioConclusao != null) resposta.setFuncionarioConclusao(new FuncionarioResumo(funcionarioConclusao.getIdFuncionario(), funcionarioConclusao.getNome()));
        return resposta;
    }
}
