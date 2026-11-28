package com.confeccontrol.repository;

import com.confeccontrol.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ItemPedido i where i.idItemPedido = :idItemPedido")
    Optional<ItemPedido> findByIdForUpdate(@Param("idItemPedido") Integer idItemPedido);

    List<ItemPedido> findByPedido_IdPedido(Integer idPedido);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ItemPedido i where i.pedido.idPedido = :idPedido order by i.idItemPedido")
    List<ItemPedido> findByPedidoForUpdate(@Param("idPedido") Integer idPedido);

    @Query("select i.pedido.idPedido from ItemPedido i where i.idItemPedido = :id")
    Optional<Integer> findPedidoId(@Param("id") Integer id);
}
