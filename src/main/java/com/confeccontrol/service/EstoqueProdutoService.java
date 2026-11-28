package com.confeccontrol.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.confeccontrol.dto.response.EstoqueProdutoResponseDTO;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.EstoqueProdutoMapper;
import com.confeccontrol.model.EstoqueProduto;
import com.confeccontrol.repository.EstoqueProdutoRepository;

@Service
public class EstoqueProdutoService {

    private final EstoqueProdutoRepository repository;
    private final EstoqueProdutoMapper estoqueProdutoMapper;

    public EstoqueProdutoService(
            EstoqueProdutoRepository repository,
            EstoqueProdutoMapper estoqueProdutoMapper) {

        this.repository = repository;
        this.estoqueProdutoMapper = estoqueProdutoMapper;
    }

    public List<EstoqueProdutoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(estoqueProdutoMapper::toResponse)
                .toList();
    }

    public EstoqueProdutoResponseDTO buscarPorId(Integer id) {
        return estoqueProdutoMapper.toResponse(
                buscarEntidadePorId(id));
    }

    public List<EstoqueProdutoResponseDTO> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }

        return repository.findByProduto_NomeContainingIgnoreCase(termo.trim())
                .stream()
                .map(estoqueProdutoMapper::toResponse)
                .toList();
    }

    private EstoqueProduto buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Estoque não encontrado com o id: " + id));
    }
}
