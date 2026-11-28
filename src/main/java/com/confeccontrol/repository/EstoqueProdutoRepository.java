package com.confeccontrol.repository;

import com.confeccontrol.model.EstoqueProduto;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EstoqueProdutoRepository extends JpaRepository<EstoqueProduto, Integer> {

    Optional<EstoqueProduto> findByProduto_IdProduto(Integer idProduto);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EstoqueProduto e WHERE e.produto.idProduto = :idProduto")
    Optional<EstoqueProduto> findByProdutoIdForUpdate(
            @Param("idProduto") Integer idProduto);

    List<EstoqueProduto> findByProduto_NomeContainingIgnoreCase(String nomeProduto);
}
