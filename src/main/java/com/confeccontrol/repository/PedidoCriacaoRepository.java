package com.confeccontrol.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.PedidoCriacao;
public interface PedidoCriacaoRepository extends JpaRepository<PedidoCriacao, Long> {
    Optional<PedidoCriacao> findByIdUsuarioAndChave(Long usuario, String chave);
}
