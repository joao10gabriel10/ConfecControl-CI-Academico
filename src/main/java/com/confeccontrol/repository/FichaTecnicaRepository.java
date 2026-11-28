package com.confeccontrol.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.confeccontrol.model.FichaTecnica;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Integer> {

    List<FichaTecnica> findByProduto_IdProduto(Integer idProduto);

    List<FichaTecnica> findAllByProduto_IdProdutoAndAtivoTrue(Integer idProduto);

    Optional<FichaTecnica> findByProduto_IdProdutoAndAtivoTrue(Integer idProduto);

    boolean existsByProduto_IdProdutoAndVersao(Integer idProduto, Integer versao);

    boolean existsByProduto_IdProdutoAndVersaoAndIdFichaTecnicaNot(
            Integer idProduto, Integer versao, Integer idFichaTecnica);

    boolean existsByProduto_IdProdutoAndAtivoTrue(Integer idProduto);

    boolean existsByProduto_IdProdutoAndAtivoTrueAndIdFichaTecnicaNot(
            Integer idProduto, Integer idFichaTecnica);
}
