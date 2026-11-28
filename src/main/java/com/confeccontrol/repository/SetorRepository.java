package com.confeccontrol.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.Setor;

public interface SetorRepository extends JpaRepository<Setor, Integer> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select s from Setor s where s.idSetor = :id")
    java.util.Optional<Setor> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);

    boolean existsByNome(String nome);

    boolean existsByNomeAndIdSetorNot(String nome, Integer idSetor);
}
