package com.confeccontrol.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.confeccontrol.dto.request.AjusteEstoqueRequestDTO;
import com.confeccontrol.dto.response.AjusteEstoqueResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.AjusteEstoqueMapper;
import com.confeccontrol.model.AjusteEstoque;
import com.confeccontrol.model.EstoqueProduto;
import com.confeccontrol.model.Produto;
import com.confeccontrol.repository.AjusteEstoqueRepository;
import com.confeccontrol.repository.EstoqueProdutoRepository;
import com.confeccontrol.repository.ProdutoRepository;

@Service
public class AjusteEstoqueService {

    private final AjusteEstoqueRepository ajusteRepository;
    private final EstoqueProdutoRepository estoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final AjusteEstoqueMapper ajusteMapper;

    public AjusteEstoqueService(
            AjusteEstoqueRepository ajusteRepository,
            EstoqueProdutoRepository estoqueRepository,
            ProdutoRepository produtoRepository,
            AjusteEstoqueMapper ajusteMapper) {

        this.ajusteRepository = ajusteRepository;
        this.estoqueRepository = estoqueRepository;
        this.produtoRepository = produtoRepository;
        this.ajusteMapper = ajusteMapper;
    }

    public List<AjusteEstoqueResponseDTO> listar() {
        return ajusteRepository.findAll().stream()
                .map(ajusteMapper::toResponse)
                .toList();
    }

    public AjusteEstoqueResponseDTO buscarPorId(Integer id) {
        return ajusteMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public AjusteEstoqueResponseDTO salvar(AjusteEstoqueRequestDTO dto) {
        Produto produto = produtoRepository.findByIdForUpdate(dto.getIdProduto())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com o id: " + dto.getIdProduto()));
        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new BusinessException("A quantidade deve ser maior que zero.");
        }
        AjusteEstoque ajuste = ajusteMapper.toEntity(dto, produto);

        EstoqueProduto estoque = estoqueRepository
                .findByProdutoIdForUpdate(produto.getIdProduto())
                .orElseGet(() -> criarEstoqueParaEntrada(dto, produto));

        if (estoque.getQuantidadeDisponivel() == null || estoque.getQuantidadeDisponivel() < 0) {
            throw new BusinessException("Produto com estoque inválido.");
        }
        if ("ENTRADA".equalsIgnoreCase(dto.getTipoMovimentacao())) {
            long saldo = (long) estoque.getQuantidadeDisponivel() + dto.getQuantidade();
            if (saldo > Integer.MAX_VALUE) {
                throw new BusinessException("O saldo resultante excede o limite de Integer.");
            }
            estoque.setQuantidadeDisponivel((int) saldo);
        } else if ("SAIDA".equalsIgnoreCase(dto.getTipoMovimentacao())) {
            if (estoque.getQuantidadeDisponivel() < dto.getQuantidade()) {
                throw new BusinessException("Estoque insuficiente.");
            }

            estoque.setQuantidadeDisponivel(
                    estoque.getQuantidadeDisponivel() - dto.getQuantidade());
        } else {
            throw new BusinessException(
                    "Tipo de movimentação inválido. Use ENTRADA ou SAIDA.");
        }

        estoqueRepository.save(estoque);
        AjusteEstoque ajusteSalvo = ajusteRepository.save(ajuste);
        return ajusteMapper.toResponse(ajusteSalvo);
    }

    private AjusteEstoque buscarEntidadePorId(Integer id) {
        return ajusteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ajuste de estoque não encontrado com o id: " + id));
    }

    private Produto buscarProdutoPorId(Integer idProduto) {
        return produtoRepository.findById(idProduto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com o id: " + idProduto));
    }

    private EstoqueProduto criarEstoqueParaEntrada(
            AjusteEstoqueRequestDTO dto,
            Produto produto) {

        if (!"ENTRADA".equalsIgnoreCase(dto.getTipoMovimentacao())) {
            throw new BusinessException("Não existe estoque para realizar saída.");
        }

        EstoqueProduto estoque = new EstoqueProduto();
        estoque.setProduto(produto);
        estoque.setQuantidadeDisponivel(0);
        return estoque;
    }
}
