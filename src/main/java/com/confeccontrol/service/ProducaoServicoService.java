package com.confeccontrol.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.confeccontrol.exception.BusinessException;

import com.confeccontrol.dto.request.ProducaoServicoRequestDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ProducaoServicoMapper;
import com.confeccontrol.model.Producao;
import com.confeccontrol.model.ProducaoServico;
import com.confeccontrol.model.Servico;
import com.confeccontrol.repository.ProducaoRepository;
import com.confeccontrol.repository.ProducaoServicoRepository;
import com.confeccontrol.repository.ServicoRepository;

@Service
@Transactional(readOnly = true)
public class ProducaoServicoService {

    private final ProducaoServicoRepository repository;
    private final ProducaoRepository producaoRepository;
    private final ServicoRepository servicoRepository;
    private final ProducaoServicoMapper producaoServicoMapper;

    public ProducaoServicoService(
            ProducaoServicoRepository repository,
            ProducaoRepository producaoRepository,
            ServicoRepository servicoRepository,
            ProducaoServicoMapper producaoServicoMapper) {

        this.repository = repository;
        this.producaoRepository = producaoRepository;
        this.servicoRepository = servicoRepository;
        this.producaoServicoMapper = producaoServicoMapper;
    }

    public List<ProducaoServicoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(producaoServicoMapper::toResponse)
                .toList();
    }

    public ProducaoServicoResponseDTO buscarPorId(Integer id) {
        return producaoServicoMapper.toResponse(
                buscarEntidadePorId(id));
    }

    public List<ProducaoServicoResponseDTO> listarPorProducao(Integer idProducao) {

        Producao producao = buscarProducaoPorId(idProducao);

        return (producao.isRoteiroCongelado()
                ? repository.findByProducao_IdProducaoOrderByOrdemExecucao(idProducao)
                : repository.findByProducao_IdProducaoOrderByServico_Ordem(idProducao))
                .stream()
                .map(producaoServicoMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoServicoResponseDTO salvar(ProducaoServicoRequestDTO dto) {

        Producao producao = bloquearProducao(dto.getIdProducao());
        validarCrudPermitido(producao);
        Servico servico = buscarServicoPorId(dto.getIdServico());

        ProducaoServico producaoServico = producaoServicoMapper.toEntity(
                dto,
                producao,
                servico);

        ProducaoServico producaoServicoSalva = repository.save(producaoServico);

        return producaoServicoMapper.toResponse(producaoServicoSalva);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoServicoResponseDTO atualizar(
            Integer id,
            ProducaoServicoRequestDTO dto) {

        ProducaoServico producaoServico = bloquearEtapaLegada(id, dto.getIdProducao());
        Producao producao = bloquearProducao(dto.getIdProducao());
        Servico servico = buscarServicoPorId(dto.getIdServico());

        producaoServicoMapper.updateEntity(
                producaoServico,
                dto,
                producao,
                servico);

        ProducaoServico producaoServicoAtualizada = repository.save(producaoServico);

        return producaoServicoMapper.toResponse(producaoServicoAtualizada);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {

        ProducaoServico producaoServico = bloquearEtapaLegada(id, null);

        try {
            repository.delete(producaoServico);
            repository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir a etapa da produção, pois existem registros vinculados.");
        }
    }

    private void validarCrudPermitido(Producao producao) {
        if (producao.isRoteiroCongelado()) {
            throw new BusinessException("Etapas de roteiro congelado não podem ser criadas, alteradas ou excluídas pelo CRUD administrativo.");
        }
    }

    private Producao bloquearProducao(Integer id) {
        return producaoRepository.findByIdForUpdate(id).orElseThrow(() ->
                new ResourceNotFoundException("Produção não encontrada com o id: " + id));
    }

    /** Produções em ordem crescente antes da etapa; relê o vínculo após a espera. */
    private ProducaoServico bloquearEtapaLegada(Integer id, Integer destino) {
        Integer origem = repository.findProducaoIdById(id).orElseThrow(() ->
                new ResourceNotFoundException("Etapa da produção não encontrada com o id: " + id));
        var ids = new java.util.TreeSet<Integer>();
        ids.add(origem);
        if (destino != null) ids.add(destino);
        for (Integer producaoId : ids) validarCrudPermitido(bloquearProducao(producaoId));
        ProducaoServico etapa = repository.findByIdForUpdate(id).orElseThrow(() ->
                new ResourceNotFoundException("Etapa da produção não encontrada com o id: " + id));
        if (etapa.getProducao() == null || !origem.equals(etapa.getProducao().getIdProducao())) {
            throw new DatabaseException("A produção da etapa mudou durante a operação. Tente novamente.");
        }
        return etapa;
    }

    private ProducaoServico buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Etapa da produção não encontrada com o id: " + id));
    }

    private Producao buscarProducaoPorId(Integer idProducao) {
        return producaoRepository.findById(idProducao)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produção não encontrada com o id: " + idProducao));
    }

    private Servico buscarServicoPorId(Integer idServico) {
        return servicoRepository.findById(idServico)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Serviço não encontrado com o id: " + idServico));
    }
}
