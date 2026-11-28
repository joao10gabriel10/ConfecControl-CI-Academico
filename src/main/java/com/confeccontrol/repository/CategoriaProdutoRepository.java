package com.confeccontrol.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.confeccontrol.model.CategoriaProduto;

import java.util.List;

public interface CategoriaProdutoRepository extends JpaRepository<CategoriaProduto, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from CategoriaProduto e where e.idCategoria = :id")
    java.util.Optional<CategoriaProduto> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);


    List<CategoriaProduto> findByNomeContainingIgnoreCase(String nome);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from CategoriaProduto e order by e.idCategoria")
    List<CategoriaProduto> findAllForUpdate();
}
