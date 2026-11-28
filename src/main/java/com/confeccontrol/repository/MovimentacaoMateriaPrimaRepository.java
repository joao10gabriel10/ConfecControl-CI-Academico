package com.confeccontrol.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.MovimentacaoMateriaPrima;

public interface MovimentacaoMateriaPrimaRepository extends JpaRepository<MovimentacaoMateriaPrima, Integer> {

    List<MovimentacaoMateriaPrima> findAllByOrderByDataMovimentacaoDesc();

    List<MovimentacaoMateriaPrima> findByProducao_IdProducaoAndOrigem(Integer idProducao, String origem);

    List<MovimentacaoMateriaPrima> findByMateriaPrima_IdMateriaPrimaOrderByDataMovimentacaoDesc(
            Integer idMateriaPrima);
}
