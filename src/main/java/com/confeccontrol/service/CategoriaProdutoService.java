package com.confeccontrol.service;

import java.util.List;
import java.util.Objects;
import java.util.Locale;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.confeccontrol.repository.CadastroVinculosRepository;

import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import com.confeccontrol.exception.DatabaseException;

import com.confeccontrol.dto.request.CategoriaProdutoRequestDTO;
import com.confeccontrol.dto.response.CategoriaProdutoResponseDTO;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.CategoriaProdutoMapper;
import com.confeccontrol.model.CategoriaProduto;
import com.confeccontrol.repository.CategoriaProdutoRepository;

@Service
public class CategoriaProdutoService {

    private final CadastroVinculosRepository vinculos;

    private final CategoriaProdutoRepository repository;
    private final CategoriaProdutoMapper mapper;

    public CategoriaProdutoService(
            CategoriaProdutoRepository repository,
            CategoriaProdutoMapper mapper,
            CadastroVinculosRepository vinculos) {
        this.repository = repository;
        this.vinculos = vinculos;
        this.mapper = mapper;
    }

    public List<CategoriaProdutoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<CategoriaProdutoResponseDTO> buscar(String termo) {
        List<CategoriaProduto> categorias;

        if (termo == null || termo.trim().isEmpty()) {
            categorias = repository.findAll();
        } else {
            categorias = repository.findByNomeContainingIgnoreCase(termo.trim());
        }

        return categorias.stream()
                .map(mapper::toResponse)
                .toList();
    }

    public CategoriaProdutoResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CategoriaProdutoResponseDTO salvar(CategoriaProdutoRequestDTO dto) {
        List<CategoriaProduto> existentes = repository.findAllForUpdate();
        dto.setNome(normalizarNome(dto.getNome()));
        validarDuplicidade(dto.getNome(), null, existentes);
        CategoriaProduto categoria = mapper.toEntity(dto);
        CategoriaProduto categoriaSalva = repository.save(categoria);

        return mapper.toResponse(categoriaSalva);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CategoriaProdutoResponseDTO atualizar(
            Integer id,
            CategoriaProdutoRequestDTO dto) {
        List<CategoriaProduto> existentes = repository.findAllForUpdate();
        CategoriaProduto categoria = existentes.stream().filter(item -> Objects.equals(item.getIdCategoria(), id))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o id: " + id));

        if (!Objects.equals(categoria.getNome(), dto.getNome()) && vinculos.categoriaPossuiProdutos(id)) {
            throw new DatabaseException("Categoria com produtos vinculados não permite alterar o nome.");
        }
        // Não reescreve nem impede salvar nomes legados mantidos exatamente iguais.
        if (!Objects.equals(categoria.getNome(), dto.getNome())) {
            dto.setNome(normalizarNome(dto.getNome()));
            validarDuplicidade(dto.getNome(), id, existentes);
        }
        mapper.updateEntity(categoria, dto);

        CategoriaProduto categoriaAtualizada = repository.save(categoria);

        return mapper.toResponse(categoriaAtualizada);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        CategoriaProduto categoria = buscarEntidadeParaAtualizacao(id);
        if (vinculos.categoriaPossuiProdutos(id)) {
            throw new DatabaseException("Não é possível excluir a categoria, pois existem produtos vinculados.");
        }
        try {
            repository.delete(categoria);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException("Não é possível excluir a categoria, pois existem registros vinculados.", exception);
        }
    }

    private CategoriaProduto buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o id: " + id));
    }

    private CategoriaProduto buscarEntidadeParaAtualizacao(Integer id) {
        return repository.findByIdForUpdate(id).orElseThrow(() ->
                new ResourceNotFoundException("Registro não encontrado com o id: " + id));
    }

    private static String normalizarNome(String nome) {
        return nome == null ? "" : nome.replaceAll("[\\s\\p{Z}]+", " ").strip();
    }

    private void validarDuplicidade(String nome, Integer id, List<CategoriaProduto> existentes) {
        String chave = normalizarNome(nome).toLowerCase(Locale.ROOT);
        if (chave.isBlank()) {
            throw new com.confeccontrol.exception.CadastroValidationException(java.util.Map.of("nome", "O nome da categoria é obrigatório."));
        }
        if (existentes.stream().anyMatch(item -> !Objects.equals(item.getIdCategoria(), id)
                && normalizarNome(item.getNome()).toLowerCase(Locale.ROOT).equals(chave))) {
            throw new DatabaseException("Já existe uma categoria com este nome. Espaços extras e diferenças entre maiúsculas e minúsculas não diferenciam categorias.");
        }
    }
}
