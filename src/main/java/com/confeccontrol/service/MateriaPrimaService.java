package com.confeccontrol.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.confeccontrol.dto.request.MateriaPrimaRequestDTO;
import com.confeccontrol.dto.response.MateriaPrimaResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.MateriaPrimaMapper;
import com.confeccontrol.model.MateriaPrima;
import com.confeccontrol.repository.MateriaPrimaRepository;

@Service
public class MateriaPrimaService {

    private final MateriaPrimaRepository repository;
    private final MateriaPrimaMapper mapper;

    public MateriaPrimaService(MateriaPrimaRepository repository, MateriaPrimaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<MateriaPrimaResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public MateriaPrimaResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    public List<MateriaPrimaResponseDTO> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String termoBusca = termo.trim();
        return repository.findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCase(
                termoBusca, termoBusca).stream().map(mapper::toResponse).toList();
    }

    public MateriaPrimaResponseDTO salvar(MateriaPrimaRequestDTO dto) {
        normalizarEValidar(dto);
        MateriaPrima entity = mapper.toEntity(dto);
        return mapper.toResponse(repository.save(entity));
    }

    public MateriaPrimaResponseDTO atualizar(Integer id, MateriaPrimaRequestDTO dto) {
        MateriaPrima entity = buscarEntidadePorId(id);
        normalizarEValidar(dto);
        mapper.updateEntity(entity, dto);
        return mapper.toResponse(repository.save(entity));
    }

    public void excluir(Integer id) {
        MateriaPrima entity = buscarEntidadePorId(id);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir a matéria-prima, pois existem registros vinculados.");
        }
    }

    private MateriaPrima buscarEntidadePorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Matéria-prima não encontrada com o id: " + id));
    }

    private void normalizarEValidar(MateriaPrimaRequestDTO dto) {
        String unidade = dto.getUnidadeMedida() == null
                ? "" : dto.getUnidadeMedida().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("UNIDADE", "METRO", "QUILO", "LITRO").contains(unidade)) {
            throw new BusinessException(
                    "Unidade de medida inválida. Use UNIDADE, METRO, QUILO ou LITRO.");
        }
        dto.setUnidadeMedida(unidade);
        if (dto.getNome() != null) {
            dto.setNome(dto.getNome().trim());
        }
        if (dto.getDescricao() != null) {
            dto.setDescricao(dto.getDescricao().trim());
        }
    }
}
