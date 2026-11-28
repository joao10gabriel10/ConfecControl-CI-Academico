package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;

import com.confeccontrol.dto.request.ProducaoRequestDTO;
import com.confeccontrol.dto.response.ProducaoResponseDTO;
import com.confeccontrol.model.Produto;
import com.confeccontrol.model.ItemPedido;
import com.confeccontrol.model.Producao;

@Component
public class ProducaoMapper {

    private final ProdutoMapper produtoMapper;

    public ProducaoMapper(ProdutoMapper produtoMapper) {
        this.produtoMapper = produtoMapper;
    }

    public Producao toEntity(
            ProducaoRequestDTO dto,
            Produto produto, ItemPedido itemPedido) {

        Producao producao = new Producao();

        producao.setDataInicio(dto.getDataInicio());
        producao.setDataFim(dto.getDataFim());
        producao.setStatus(dto.getStatus());
        producao.setProduto(produto);
        producao.setItemPedido(itemPedido);
        producao.setOrigem(dto.getOrigem());
        producao.setQuantidadePlanejada(dto.getQuantidadePlanejada());
        producao.setQuantidadeProduzida(dto.getQuantidadeProduzida());

        return producao;
    }

    public void updateEntity(
            Producao producao,
            ProducaoRequestDTO dto,
            Produto produto, ItemPedido itemPedido) {

        producao.setDataInicio(dto.getDataInicio());
        producao.setDataFim(dto.getDataFim());
        producao.setStatus(dto.getStatus());
        producao.setProduto(produto);
        producao.setItemPedido(itemPedido);
        producao.setOrigem(dto.getOrigem());
        producao.setQuantidadePlanejada(dto.getQuantidadePlanejada());
        producao.setQuantidadeProduzida(dto.getQuantidadeProduzida());
    }

    public ProducaoResponseDTO toResponse(Producao producao) {

        ProducaoResponseDTO resposta = new ProducaoResponseDTO(
                producao.getIdProducao(),
                producao.getDataInicio(),
                producao.getDataFim(),
                producao.getStatus(),
                producao.getOrigem(),
                producao.getQuantidadePlanejada(),
                producao.getQuantidadeProduzida(),
                producao.getProduto() == null ? null : produtoMapper.toResponse(producao.getProduto()),
                producao.getItemPedido() == null ? null : producao.getItemPedido().getIdItemPedido());
        if (producao.getFichaTecnica() != null) {
            resposta.setIdFichaTecnicaUtilizada(producao.getFichaTecnica().getIdFichaTecnica());
            resposta.setVersaoFichaTecnicaUtilizada(producao.getFichaTecnica().getVersao());
        }
        resposta.setRoteiroCongelado(producao.isRoteiroCongelado());
        return resposta;
    }
}
