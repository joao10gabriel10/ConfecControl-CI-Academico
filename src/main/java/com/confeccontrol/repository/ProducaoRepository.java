package com.confeccontrol.repository;

import com.confeccontrol.model.Producao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProducaoRepository extends JpaRepository<Producao, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producao p where p.idProducao = :idProducao")
    Optional<Producao> findByIdForUpdate(@Param("idProducao") Integer idProducao);

    List<Producao> findByItemPedido_IdItemPedido(Integer idItemPedido);
    boolean existsByItemPedido_IdItemPedido(Integer idItemPedido);

    boolean existsByFichaTecnica_IdFichaTecnica(Integer idFichaTecnica);
}
