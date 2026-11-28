package com.confeccontrol.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.model.ItemPedido;

/** Invariantes compartilhadas pelos caminhos legado, atômico e de finalização. */
public final class PedidoRegras {
    private PedidoRegras() {}
    static void validarFormaPagamento(String valor) {
        if (valor == null || !Set.of("PIX", "CARTAO_CREDITO", "CARTAO_DEBITO", "DINHEIRO").contains(valor))
            throw new BusinessException("Selecione uma forma de pagamento válida.");
    }
    public static String status(String value) { return value == null ? "" : value.trim().toUpperCase(Locale.ROOT); }
    public static boolean aberto(String value) { return Set.of("ABERTO", "PENDENTE").contains(status(value)); }
    public static void validarCriacao(String value) {
        if (!aberto(value)) throw new BusinessException("Novo pedido deve ter situação ABERTO ou PENDENTE. A finalização exige pedido e itens já cadastrados e validados.");
    }
    public static BigDecimal dinheiro(Double value) {
        if (value == null || !Double.isFinite(value)) throw new BusinessException("O valor total deve ser finito, positivo e possuir no máximo duas casas decimais.");
        return dinheiro(BigDecimal.valueOf(value));
    }
    public static BigDecimal dinheiro(BigDecimal value) {
        if (value == null || value.signum() <= 0) throw new BusinessException("Os valores dos itens e do pedido devem ser maiores que zero.");
        try { return value.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException e) { throw new BusinessException("Valores monetários devem possuir no máximo duas casas decimais."); }
    }
    public static void validarQuantidade(Integer value) {
        if (value == null || value <= 0) throw new BusinessException("A quantidade do item deve ser inteira e maior que zero.");
    }
    public static BigDecimal total(List<ItemPedido> itens) {
        if (itens.isEmpty()) throw new BusinessException("Não é possível finalizar ou cadastrar um pedido completo sem itens.");
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            if (item.getProduto() == null || item.getProduto().getIdProduto() == null)
                throw new BusinessException("Todos os itens devem possuir produto cadastrado.");
            validarQuantidade(item.getQuantidade());
            total = total.add(dinheiro(item.getPrecoUnitario()).multiply(BigDecimal.valueOf(item.getQuantidade())));
        }
        return total;
    }
    public static void conferirTotal(Double informado, BigDecimal calculado) {
        if (dinheiro(informado).compareTo(calculado) != 0)
            throw new BusinessException("O valor total do pedido deve corresponder à soma dos seus itens.");
    }
}
