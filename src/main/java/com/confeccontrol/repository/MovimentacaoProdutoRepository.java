package com.confeccontrol.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.MovimentacaoProduto;

public interface MovimentacaoProdutoRepository extends JpaRepository<MovimentacaoProduto, Integer> {
    List<MovimentacaoProduto> findByProducao_IdProducao(Integer idProducao);
}
