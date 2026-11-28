package com.confeccontrol.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class EntradaProducaoService {
    private static final String ORIGEM = "FINALIZACAO_PRODUCAO";
    private final ProdutoRepository produtos;
    private final EstoqueProdutoRepository estoques;
    private final MovimentacaoProdutoRepository movimentos;

    public EntradaProducaoService(ProdutoRepository produtos, EstoqueProdutoRepository estoques,
            MovimentacaoProdutoRepository movimentos) {
        this.produtos = produtos;
        this.estoques = estoques;
        this.movimentos = movimentos;
    }

    public void validarNaoRegistrada(Producao producao) {
        if (!movimentos.findByProducao_IdProducao(producao.getIdProducao()).isEmpty()) {
            throw new BusinessException("Produção não finalizada possui entrada de estoque inconsistente.");
        }
    }

    public void validarRegistrada(Producao producao) {
        var registros = movimentos.findByProducao_IdProducao(producao.getIdProducao());
        if (registros.size() != 1) throw inconsistente();
        var movimento = registros.get(0);
        if (producao.getProduto() == null || movimento.getProduto() == null
                || movimento.getProducao() == null
                || !Objects.equals(producao.getIdProducao(), movimento.getProducao().getIdProducao())
                || !Objects.equals(producao.getProduto().getIdProduto(), movimento.getProduto().getIdProduto())
                || !ORIGEM.equals(movimento.getOrigem()) || !"ENTRADA".equals(movimento.getTipoMovimentacao())
                || movimento.getQuantidade() == null || movimento.getQuantidade() <= 0
                || !Objects.equals(producao.getQuantidadeProduzida(), movimento.getQuantidade())
                || movimento.getDataMovimentacao() == null
                || !Objects.equals(producao.getDataFim(), movimento.getDataMovimentacao())
                || movimento.getDataRegistro() == null) {
            throw inconsistente();
        }
    }

    public void registrar(Producao producao, Integer quantidade, LocalDate dataFim) {
        if (quantidade == null || quantidade <= 0 || dataFim == null) {
            throw new BusinessException("A entrada exige quantidade positiva e data de movimentação.");
        }
        Integer idProduto = producao.getProduto().getIdProduto();
        Produto produto = produtos.findByIdForUpdate(idProduto).orElseThrow(() ->
                new ResourceNotFoundException("Produto não encontrado com o id: " + idProduto));
        // Consultar somente após obter o coordenador, inclusive quando ainda não há estoque.
        EstoqueProduto estoque = estoques.findByProdutoIdForUpdate(idProduto).orElseGet(() -> {
            EstoqueProduto novo = new EstoqueProduto();
            novo.setProduto(produto);
            novo.setQuantidadeDisponivel(0);
            return novo;
        });
        Integer saldo = estoque.getQuantidadeDisponivel();
        if (saldo == null || saldo < 0) throw new BusinessException("Produto com estoque inválido.");
        long resultado = (long) saldo + quantidade;
        if (resultado > Integer.MAX_VALUE) throw new BusinessException("O saldo resultante excede o limite de Integer.");
        estoque.setQuantidadeDisponivel((int) resultado);
        estoques.save(estoque);

        MovimentacaoProduto movimento = new MovimentacaoProduto();
        movimento.setProduto(produto);
        movimento.setProducao(producao);
        movimento.setOrigem(ORIGEM);
        movimento.setTipoMovimentacao("ENTRADA");
        movimento.setQuantidade(quantidade);
        movimento.setDataMovimentacao(dataFim);
        movimento.setDataRegistro(LocalDateTime.now());
        movimentos.save(movimento);
    }

    private BusinessException inconsistente() {
        return new BusinessException("Produção finalizada sem entrada de estoque consistente. Não é permitida entrada retroativa automática.");
    }
}
