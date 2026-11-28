package com.confeccontrol.service;

import java.util.List;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.confeccontrol.repository.CadastroVinculosRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.confeccontrol.dto.request.ProdutoRequestDTO;
import com.confeccontrol.dto.response.ProdutoResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ProdutoMapper;
import com.confeccontrol.model.CategoriaProduto;
import com.confeccontrol.model.Produto;
import com.confeccontrol.repository.CategoriaProdutoRepository;
import com.confeccontrol.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final CadastroVinculosRepository vinculos;

    private final ProdutoRepository produtoRepository;
    private final CategoriaProdutoRepository categoriaRepository;
    private final ProdutoMapper produtoMapper;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaProdutoRepository categoriaRepository,
            ProdutoMapper produtoMapper,
            CadastroVinculosRepository vinculos) {

        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.vinculos = vinculos;
        this.produtoMapper = produtoMapper;
    }

    public List<ProdutoResponseDTO> listar() {
        return produtoRepository.findAll()
                .stream()
                .map(produtoMapper::toResponse)
                .toList();
    }

    public List<ProdutoResponseDTO> buscar(String termo) {

        List<Produto> produtos;

        if (termo == null || termo.trim().isEmpty()) {
            produtos = produtoRepository.findAll();
        } else {
            String termoBusca = termo.trim();

            produtos = produtoRepository
                    .findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCaseOrCategoria_NomeContainingIgnoreCase(
                            termoBusca,
                            termoBusca,
                            termoBusca);
        }

        return produtos.stream()
                .map(produtoMapper::toResponse)
                .toList();
    }

    public ProdutoResponseDTO buscarPorId(Integer id) {
        return produtoMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProdutoResponseDTO salvar(ProdutoRequestDTO dto) {

        CategoriaProduto categoria = buscarCategoriaPorId(dto.getIdCategoria());

        Produto produto = produtoMapper.toEntity(dto, categoria);

        Produto produtoSalvo = produtoRepository.save(produto);

        return produtoMapper.toResponse(produtoSalvo);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProdutoResponseDTO atualizar(
            Integer id,
            ProdutoRequestDTO dto) {

        Produto produto = buscarEntidadeParaAtualizacao(id);

        CategoriaProduto categoria = buscarCategoriaPorId(dto.getIdCategoria());

        boolean identidadeAlterada = !Objects.equals(produto.getNome(), dto.getNome())
                || !Objects.equals(produto.getDescricao(), dto.getDescricao())
                || !Objects.equals(produto.getCategoria() == null ? null : produto.getCategoria().getIdCategoria(), dto.getIdCategoria());
        if (identidadeAlterada && vinculos.produtoPossuiVinculos(id)) {
            throw new DatabaseException("Produto com registros vinculados permite alterar somente o preço de catálogo. Nome, descrição e categoria devem ser preservados.");
        }
        produtoMapper.updateEntity(produto, dto, categoria);

        Produto produtoAtualizado = produtoRepository.save(produto);

        return produtoMapper.toResponse(produtoAtualizado);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {

        Produto produto = buscarEntidadeParaAtualizacao(id);

        if (vinculos.produtoPossuiVinculos(id)) {
            throw new DatabaseException("Não é possível excluir o produto, pois existem pedidos, fichas, produções, estoque, movimentações ou ajustes vinculados.");
        }
        try {
            produtoRepository.delete(produto);
            produtoRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir o produto, pois existem registros vinculados.");
        }
    }

    private Produto buscarEntidadePorId(Integer id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com o id: " + id));
    }

    private CategoriaProduto buscarCategoriaPorId(Integer idCategoria) {
        return categoriaRepository.findByIdForUpdate(idCategoria)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria não encontrada com o id: " + idCategoria));
    }

    private Produto buscarEntidadeParaAtualizacao(Integer id) {
        return produtoRepository.findByIdForUpdate(id).orElseThrow(() ->
                new ResourceNotFoundException("Registro não encontrado com o id: " + id));
    }
}