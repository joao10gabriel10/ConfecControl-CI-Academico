package com.confeccontrol.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.MateriaPrima;

public interface MateriaPrimaRepository extends JpaRepository<MateriaPrima, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_READ)
    @org.springframework.data.jpa.repository.Query("select e from MateriaPrima e where e.idMateriaPrima = :id")
    java.util.Optional<MateriaPrima> findByIdForRead(
            @org.springframework.data.repository.query.Param("id") Integer id);


    List<MateriaPrima> findByNomeContainingIgnoreCaseOrDescricaoContainingIgnoreCase(
            String nome, String descricao);
}
