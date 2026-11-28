package com.confeccontrol.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.confeccontrol.dto.response.EstoqueMateriaPrimaResponseDTO;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.EstoqueMateriaPrimaMapper;
import com.confeccontrol.model.EstoqueMateriaPrima;
import com.confeccontrol.repository.EstoqueMateriaPrimaRepository;
import com.confeccontrol.repository.MateriaPrimaRepository;

@Service
public class EstoqueMateriaPrimaService {

    private final EstoqueMateriaPrimaRepository repository;
    private final MateriaPrimaRepository materiaPrimaRepository;
    private final EstoqueMateriaPrimaMapper mapper;

    public EstoqueMateriaPrimaService(EstoqueMateriaPrimaRepository repository,
            MateriaPrimaRepository materiaPrimaRepository, EstoqueMateriaPrimaMapper mapper) {
        this.repository = repository;
        this.materiaPrimaRepository = materiaPrimaRepository;
        this.mapper = mapper;
    }

    public List<EstoqueMateriaPrimaResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public EstoqueMateriaPrimaResponseDTO buscarPorId(Integer id) {
        EstoqueMateriaPrima estoque = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estoque de matéria-prima não encontrado com o id: " + id));
        return mapper.toResponse(estoque);
    }

    public EstoqueMateriaPrimaResponseDTO buscarPorMateriaPrima(Integer idMateriaPrima) {
        if (!materiaPrimaRepository.existsById(idMateriaPrima)) {
            throw new ResourceNotFoundException(
                    "Matéria-prima não encontrada com o id: " + idMateriaPrima);
        }
        EstoqueMateriaPrima estoque = repository.findByMateriaPrima_IdMateriaPrima(idMateriaPrima)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estoque não encontrado para a matéria-prima com o id: " + idMateriaPrima));
        return mapper.toResponse(estoque);
    }

    public List<EstoqueMateriaPrimaResponseDTO> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        return repository.findByMateriaPrima_NomeContainingIgnoreCase(termo.trim())
                .stream().map(mapper::toResponse).toList();
    }
}
