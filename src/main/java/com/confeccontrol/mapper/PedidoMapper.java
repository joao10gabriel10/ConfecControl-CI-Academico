package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.PedidoRequestDTO;
import com.confeccontrol.dto.response.ClienteResponseDTO;
import com.confeccontrol.dto.response.PedidoResponseDTO;
import com.confeccontrol.model.Cliente;
import com.confeccontrol.model.Pedido;

@Component
public class PedidoMapper {

    public Pedido toEntity(PedidoRequestDTO dto, Cliente cliente) {
        Pedido pedido = new Pedido();

        pedido.setDataPedido(dto.getDataPedido());
        pedido.setStatus(dto.getStatus());
        pedido.setFormaPagamento(dto.getFormaPagamento());
        pedido.setCondicaoPagamento(dto.getCondicaoPagamento());
        pedido.setVencimentoAcordado(dto.getVencimentoAcordado());
        pedido.setParcelas(dto.getParcelas());
        pedido.setValorTotal(dto.getValorTotal());
        pedido.setCliente(cliente);

        return pedido;
    }

    public void updateEntity(
            Pedido pedido,
            PedidoRequestDTO dto,
            Cliente cliente) {

        pedido.setDataPedido(dto.getDataPedido());
        pedido.setStatus(dto.getStatus());
        pedido.setFormaPagamento(dto.getFormaPagamento());
        pedido.setCondicaoPagamento(dto.getCondicaoPagamento());
        pedido.setVencimentoAcordado(dto.getVencimentoAcordado());
        pedido.setParcelas(dto.getParcelas());
        pedido.setValorTotal(dto.getValorTotal());
        pedido.setCliente(cliente);
    }

    public PedidoResponseDTO toResponse(Pedido pedido) {

        ClienteResponseDTO clienteResponse = null;

        if (pedido.getCliente() != null) {
            clienteResponse = new ClienteResponseDTO(
                    pedido.getCliente().getIdCliente(),
                    pedido.getCliente().getNome(),
                    pedido.getCliente().getTelefone(),
                    pedido.getCliente().getEmail());
        }

        PedidoResponseDTO resposta = new PedidoResponseDTO(
                pedido.getIdPedido(),
                pedido.getDataPedido(),
                pedido.getStatus(),
                pedido.getFormaPagamento(),
                pedido.getParcelas(),
                pedido.getValorTotal(),
                clienteResponse);
        resposta.setCondicaoPagamento(pedido.getCondicaoPagamento());
        resposta.setVencimentoAcordado(pedido.getVencimentoAcordado());
        return resposta;
    }
}
