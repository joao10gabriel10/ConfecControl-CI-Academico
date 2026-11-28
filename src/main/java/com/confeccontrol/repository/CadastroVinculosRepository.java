package com.confeccontrol.repository;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

/** Consultas limitadas a um resultado; nunca removem dependencias. */
@Repository
public class CadastroVinculosRepository {
    private final EntityManager entityManager;
    public CadastroVinculosRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    public boolean clientePossuiPedidos(Integer id) {
        return existe("select e.idPedido from Pedido e where e.cliente.idCliente = :id", id);
    }
    // Conservador: qualquer produto vinculado protege o nome da categoria.
    public boolean categoriaPossuiProdutos(Integer id) {
        return existe("select e.idProduto from Produto e where e.categoria.idCategoria = :id", id);
    }
    public boolean produtoPossuiVinculos(Integer id) {
        return existe("select e.idItemPedido from ItemPedido e where e.produto.idProduto = :id", id)
            || existe("select e.idFichaTecnica from FichaTecnica e where e.produto.idProduto = :id", id)
            || existe("select e.idProducao from Producao e where e.produto.idProduto = :id", id)
            || existe("select e.idEstoque from EstoqueProduto e where e.produto.idProduto = :id", id)
            || existe("select e.idMovimentacaoProduto from MovimentacaoProduto e where e.produto.idProduto = :id", id)
            || existe("select e.idAjuste from AjusteEstoque e where e.produto.idProduto = :id", id);
    }
    private boolean existe(String jpql, Integer id) {
        return !entityManager.createQuery(jpql).setParameter("id", id).setMaxResults(1).getResultList().isEmpty();
    }
}
