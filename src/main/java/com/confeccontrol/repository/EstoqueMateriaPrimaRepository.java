package com.confeccontrol.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.confeccontrol.model.EstoqueMateriaPrima;

public interface EstoqueMateriaPrimaRepository extends JpaRepository<EstoqueMateriaPrima, Integer> {

    Optional<EstoqueMateriaPrima> findByMateriaPrima_IdMateriaPrima(Integer idMateriaPrima);

    List<EstoqueMateriaPrima> findByMateriaPrima_NomeContainingIgnoreCase(String nome);

    // Reservado para futuras movimentações, dentro de uma transação.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e
            from EstoqueMateriaPrima e
            where e.materiaPrima.idMateriaPrima = :idMateriaPrima
            """)
    Optional<EstoqueMateriaPrima> findByMateriaPrimaIdForUpdate(
            @Param("idMateriaPrima") Integer idMateriaPrima);
}
