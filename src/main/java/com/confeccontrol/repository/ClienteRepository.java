package com.confeccontrol.repository;

import com.confeccontrol.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Cliente e where e.idCliente = :id")
    java.util.Optional<Cliente> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);


    List<Cliente> findByNomeContainingIgnoreCaseOrTelefoneContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String nome,
            String telefone,
            String email
    );
}
