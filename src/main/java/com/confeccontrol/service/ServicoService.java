package com.confeccontrol.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.confeccontrol.dto.request.ServicoRequestDTO;
import com.confeccontrol.dto.response.ServicoResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ServicoMapper;
import com.confeccontrol.model.Servico;
import com.confeccontrol.repository.ServicoRepository;
import com.confeccontrol.repository.SetorRepository;
import com.confeccontrol.model.Setor;
import com.confeccontrol.exception.BusinessException;

@Service
public class ServicoService {

    private final ServicoRepository repository;
    private final ServicoMapper mapper;
    private final SetorRepository setorRepository;

    public ServicoService(
            ServicoRepository repository,
            ServicoMapper mapper, SetorRepository setorRepository) {

        this.repository = repository;
        this.mapper = mapper;
        this.setorRepository = setorRepository;
    }

    public List<ServicoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ServicoResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    public ServicoResponseDTO salvar(ServicoRequestDTO dto) {
        Setor setor = buscarSetorPorId(dto.getIdSetor());
        Servico servico = mapper.toEntity(dto, setor);

        Servico servicoSalvo = repository.save(servico);

        return mapper.toResponse(servicoSalvo);
    }

    @Transactional
    public ServicoResponseDTO atualizar(
            Integer id,
            ServicoRequestDTO dto) {

        Servico servico = buscarEntidadePorId(id);

        Setor setor = buscarSetorPorId(dto.getIdSetor());
        mapper.updateEntity(servico, dto, setor);

        Servico servicoAtualizado = repository.save(servico);

        return mapper.toResponse(servicoAtualizado);
    }

    @Transactional
    public ServicoResponseDTO alterarSituacao(Integer id, Boolean ativo) {
        if (ativo == null) {
            throw new BusinessException("A situação do serviço é obrigatória.");
        }
        Servico servico = buscarEntidadePorId(id);
        servico.setAtivo(ativo);
        return mapper.toResponse(repository.saveAndFlush(servico));
    }

    public void excluir(Integer id) {
        Servico servico = buscarEntidadePorId(id);

        try {
            repository.delete(servico);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir o serviço, pois existem registros vinculados.");
        }
    }

    private Setor buscarSetorPorId(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException("Informe um identificador de setor válido.");
        }
        return setorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Setor não encontrado com o id: " + id));
    }

    private Servico buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Serviço não encontrado com o id: " + id));
    }
}
