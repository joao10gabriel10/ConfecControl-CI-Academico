package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ItemPedidoRequestDTO;
import com.confeccontrol.dto.response.ItemPedidoResponseDTO;
import com.confeccontrol.model.ItemPedido;
import com.confeccontrol.model.Pedido;
import com.confeccontrol.model.Produto;

@Component
public class ItemPedidoMapper {

    private final PedidoMapper pedidoMapper;
    private final ProdutoMapper produtoMapper;

    public ItemPedidoMapper(
            PedidoMapper pedidoMapper,
            ProdutoMapper produtoMapper) {

        this.pedidoMapper = pedidoMapper;
        this.produtoMapper = produtoMapper;
    }

    public ItemPedido toEntity(
            ItemPedidoRequestDTO dto,
            Pedido pedido,
            Produto produto) {

        ItemPedido itemPedido = new ItemPedido();

        itemPedido.setQuantidade(dto.getQuantidade());
        itemPedido.setPrecoUnitario(dto.getPrecoUnitario());
        itemPedido.setPedido(pedido);
        itemPedido.setProduto(produto);

        return itemPedido;
    }

    public void updateEntity(
            ItemPedido itemPedido,
            ItemPedidoRequestDTO dto,
            Pedido pedido,
            Produto produto) {

        itemPedido.setQuantidade(dto.getQuantidade());
        itemPedido.setPrecoUnitario(dto.getPrecoUnitario());
        itemPedido.setPedido(pedido);
        itemPedido.setProduto(produto);
    }

    public ItemPedidoResponseDTO toResponse(ItemPedido itemPedido) {

        return new ItemPedidoResponseDTO(
                itemPedido.getIdItemPedido(),
                itemPedido.getQuantidade(),
                itemPedido.getPrecoUnitario(),
                pedidoMapper.toResponse(itemPedido.getPedido()),
                produtoMapper.toResponse(itemPedido.getProduto()));
    }
}