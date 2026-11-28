package com.confeccontrol.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.Funcionario;
import com.confeccontrol.model.TipoFuncionario;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    @org.springframework.data.jpa.repository.Query("select f.setor.idSetor from Funcionario f where f.idFuncionario = :id")
    java.util.Optional<Integer> findSetorIdById(@org.springframework.data.repository.query.Param("id") Long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select f from Funcionario f where f.idFuncionario = :id")
    java.util.Optional<Funcionario> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);

    boolean existsBySetorIdSetorAndTipoAndAtivoTrue(Integer idSetor, TipoFuncionario tipo);
    boolean existsBySetorIdSetorAndTipoAndAtivoTrueAndIdFuncionarioNot(
            Integer idSetor, TipoFuncionario tipo, Long idFuncionario);
}
