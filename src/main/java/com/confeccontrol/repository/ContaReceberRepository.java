package com.confeccontrol.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.confeccontrol.model.ContaReceber;

import java.util.List;

public interface ContaReceberRepository extends JpaRepository<ContaReceber, Integer> {

    List<ContaReceber> findByPedido_Cliente_NomeContainingIgnoreCase(String nomeCliente);
    List<ContaReceber> findByPedido_IdPedido(Integer idPedido);
    @org.springframework.data.jpa.repository.Query("select c.pedido.idPedido from ContaReceber c where c.idContaReceber = :id")
    java.util.Optional<Integer> findPedidoId(@org.springframework.data.repository.query.Param("id") Integer id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from ContaReceber c where c.idContaReceber = :id")
    java.util.Optional<ContaReceber> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);
}
