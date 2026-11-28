package com.confeccontrol.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.RecebimentoConta;
public interface RecebimentoContaRepository extends JpaRepository<RecebimentoConta,Long> {
    Optional<RecebimentoConta> findByConta_IdContaReceber(Integer id);
    Optional<RecebimentoConta> findByChave(String chave);
}
