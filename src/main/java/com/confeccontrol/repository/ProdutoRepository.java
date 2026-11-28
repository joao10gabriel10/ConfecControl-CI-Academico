package com.confeccontrol.repository;

import com.confeccontrol.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Produto e where e.idProduto = :id")
    java.util.Optional<Produto> findByIdForUpdate(
            @org.springframework.data.repository.query.Param("id") Integer id);


    List<Produto> findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCaseOrCategoria_NomeContainingIgnoreCase(
            String nome,
            String descricao,
            String nomeCategoria
    );
}
