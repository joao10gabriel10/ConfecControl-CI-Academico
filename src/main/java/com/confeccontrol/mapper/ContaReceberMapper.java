package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ContaReceberRequestDTO;
import com.confeccontrol.dto.response.ContaReceberResponseDTO;
import com.confeccontrol.model.ContaReceber;
import com.confeccontrol.model.Pedido;

@Component
public class ContaReceberMapper {
    private final PedidoMapper pedidoMapper;

    public ContaReceberMapper(PedidoMapper pedidoMapper) {
        this.pedidoMapper = pedidoMapper;
    }

    public ContaReceber toEntity(ContaReceberRequestDTO dto, Pedido pedido) {
        ContaReceber conta = new ContaReceber();
        conta.setPedido(pedido);
        conta.setValor(dto.getValor());
        conta.setFormaPagamento(dto.getFormaPagamento());
        conta.setStatus(dto.getStatus());
        conta.setDataVencimento(dto.getDataVencimento());
        return conta;
    }

    public void updateEntity(ContaReceber conta, ContaReceberRequestDTO dto, Pedido pedido) {
        conta.setPedido(pedido);
        conta.setValor(dto.getValor());
        conta.setFormaPagamento(dto.getFormaPagamento());
        conta.setStatus(dto.getStatus());
        conta.setDataVencimento(dto.getDataVencimento());
    }

    public ContaReceberResponseDTO toResponse(ContaReceber conta) {
        return new ContaReceberResponseDTO(conta.getIdContaReceber(),
                pedidoMapper.toResponse(conta.getPedido()), conta.getValor(), conta.getFormaPagamento(),
                conta.getStatus(), conta.getDataVencimento());
    }
}
