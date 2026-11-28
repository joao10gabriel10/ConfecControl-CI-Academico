package com.confeccontrol.service;

import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.Map;
import java.util.HashMap;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import com.confeccontrol.dto.request.ItemPedidoRequestDTO;
import com.confeccontrol.dto.response.ItemPedidoResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ItemPedidoMapper;
import com.confeccontrol.model.ItemPedido;
import com.confeccontrol.model.Pedido;
import com.confeccontrol.model.Produto;
import com.confeccontrol.repository.ItemPedidoRepository;
import com.confeccontrol.repository.PedidoRepository;
import com.confeccontrol.repository.ProdutoRepository;
import com.confeccontrol.repository.ProducaoRepository;

@Service
public class ItemPedidoService {

    private final ItemPedidoRepository repository;
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoMapper itemPedidoMapper;
    private final ProducaoRepository producoes;

    public ItemPedidoService(
            ItemPedidoRepository repository,
            PedidoRepository pedidoRepository,
            ProdutoRepository produtoRepository,
            ItemPedidoMapper itemPedidoMapper, ProducaoRepository producoes) {

        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.itemPedidoMapper = itemPedidoMapper;
        this.producoes = producoes;
    }

    public List<ItemPedidoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(itemPedidoMapper::toResponse)
                .toList();
    }

    public ItemPedidoResponseDTO buscarPorId(Integer id) {
        return itemPedidoMapper.toResponse(
                buscarEntidadePorId(id));
    }

    public List<ItemPedidoResponseDTO> listarPorPedido(Integer idPedido) {

        buscarPedidoPorId(idPedido);

        return repository.findByPedido_IdPedido(idPedido)
                .stream()
                .map(itemPedidoMapper::toResponse)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ItemPedidoResponseDTO salvar(ItemPedidoRequestDTO dto) {

        Pedido pedido = bloquearPedido(dto.getIdPedido());
        validarPedidoNaoFinalizado(pedido);
        validarValores(dto);

        Produto produto = buscarProdutoPorId(dto.getIdProduto());

        ItemPedido itemPedido = itemPedidoMapper.toEntity(
                dto,
                pedido,
                produto);

        ItemPedido itemSalvo = repository.save(itemPedido);

        return itemPedidoMapper.toResponse(itemSalvo);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ItemPedidoResponseDTO atualizar(
            Integer id,
            ItemPedidoRequestDTO dto) {

        Integer origem = repository.findPedidoId(id).orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado com o id: " + id));
        Map<Integer, Pedido> pais = new HashMap<>();
        for (Integer parent : new TreeSet<>(List.of(origem, dto.getIdPedido()))) pais.put(parent, bloquearPedido(parent));
        validarPedidoNaoFinalizado(pais.get(origem));
        ItemPedido itemPedido = repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado com o id: " + id));
        if (!Objects.equals(itemPedido.getPedido().getIdPedido(), origem)) throw new BusinessException("O item foi alterado por outra operação. Atualize os dados.");
        Pedido pedido = pais.get(dto.getIdPedido());
        validarPedidoNaoFinalizado(pedido);
        validarValores(dto);
        boolean mudou = !Objects.equals(origem, dto.getIdPedido())
            || itemPedido.getProduto() == null || !Objects.equals(itemPedido.getProduto().getIdProduto(), dto.getIdProduto())
            || !Objects.equals(itemPedido.getQuantidade(), dto.getQuantidade())
            || itemPedido.getPrecoUnitario() == null || itemPedido.getPrecoUnitario().compareTo(dto.getPrecoUnitario()) != 0;
        if (producoes.existsByItemPedido_IdItemPedido(id) && mudou)
            throw new BusinessException("Item com produção vinculada não permite alterar produto, quantidade, pedido ou preço registrado.");
        if (!mudou) return itemPedidoMapper.toResponse(itemPedido);

        Produto produto = buscarProdutoPorId(dto.getIdProduto());

        itemPedidoMapper.updateEntity(
                itemPedido,
                dto,
                pedido,
                produto);

        ItemPedido itemAtualizado = repository.save(itemPedido);

        return itemPedidoMapper.toResponse(itemAtualizado);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {

        Integer origem = repository.findPedidoId(id).orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado com o id: " + id));
        validarPedidoNaoFinalizado(bloquearPedido(origem));
        ItemPedido itemPedido = repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado com o id: " + id));
        if (!Objects.equals(itemPedido.getPedido().getIdPedido(), origem)) throw new BusinessException("O item foi alterado por outra operação. Atualize os dados.");
        if (producoes.existsByItemPedido_IdItemPedido(id)) throw new BusinessException("Item com produção vinculada não pode ser excluído.");

        try {
            repository.delete(itemPedido);
            repository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir o item do pedido, pois existem registros vinculados.");
        }
    }

    private ItemPedido buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item do pedido não encontrado com o id: " + id));
    }

    private Pedido buscarPedidoPorId(Integer idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido não encontrado com o id: " + idPedido));
    }

    private Produto buscarProdutoPorId(Integer idProduto) {
        return produtoRepository.findById(idProduto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com o id: " + idProduto));
    }

    private void validarPedidoNaoFinalizado(Pedido pedido) {
        if (pedido != null && "FINALIZADO".equals(PedidoRegras.status(pedido.getStatus()))) {
            throw new BusinessException(
                    "Não é possível alterar itens de um pedido finalizado.");
        }
        if (pedido == null || !PedidoRegras.aberto(pedido.getStatus())) throw new BusinessException("Somente pedido aberto permite alterar itens.");
    }

    private Pedido bloquearPedido(Integer id) {
        return pedidoRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o id: " + id));
    }
    private void validarValores(ItemPedidoRequestDTO dto) {
        PedidoRegras.validarQuantidade(dto.getQuantidade());
        dto.setPrecoUnitario(PedidoRegras.dinheiro(dto.getPrecoUnitario()));
    }
}
