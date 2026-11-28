package com.confeccontrol.repository;

import com.confeccontrol.model.ProducaoServico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProducaoServicoRepository extends JpaRepository<ProducaoServico, Integer> {
    @org.springframework.data.jpa.repository.Query("""
            select new com.confeccontrol.dto.response.EtapaOperacionalResponseDTO(
                e.idProducaoServico, p.idProducao, produto.idProduto, produto.nome,
                e.nomeServicoSnapshot, e.nomeSetorSnapshot, e.ordemExecucao, e.statusOperacional,
                e.quantidadeRecebida, e.quantidadeProcessada, e.quantidadePerdida,
                e.dataHoraInicio, e.dataHoraFim)
            from ProducaoServico e join e.producao p left join p.produto produto
            where p.roteiroCongelado = true and e.setor is not null
                and (:idSetor is null or e.setor.idSetor = :idSetor)
                and (:idEtapa is null or e.idProducaoServico = :idEtapa)
            order by p.idProducao, e.ordemExecucao, e.idProducaoServico
            """)
    List<com.confeccontrol.dto.response.EtapaOperacionalResponseDTO> consultarOperacionais(
            @org.springframework.data.repository.query.Param("idSetor") Integer idSetor,
            @org.springframework.data.repository.query.Param("idEtapa") Integer idEtapa);

    @org.springframework.data.jpa.repository.Query("select e.setor.idSetor from ProducaoServico e where e.idProducaoServico = :id")
    java.util.Optional<Integer> findSetorCongeladoIdById(@org.springframework.data.repository.query.Param("id") Integer id);

    boolean existsByProducao_IdProducao(Integer idProducao);

    List<ProducaoServico> findByProducao_IdProducaoOrderByServico_Ordem(Integer idProducao);

    List<ProducaoServico> findByProducao_IdProducaoOrderByOrdemExecucao(Integer idProducao);

    @org.springframework.data.jpa.repository.Query("select e.producao.idProducao from ProducaoServico e where e.idProducaoServico = :id")
    java.util.Optional<Integer> findProducaoIdById(@org.springframework.data.repository.query.Param("id") Integer id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from ProducaoServico e where e.idProducaoServico = :id")
    java.util.Optional<ProducaoServico> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Integer id);
}
