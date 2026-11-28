package com.confeccontrol.repository;

import com.confeccontrol.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Integer> {
    /** Projeção escalar: uma única leitura, sem depender de entidades EAGER já carregadas. */
    interface ConfiguracaoEtapa {
        Integer getIdServico();
        Integer getOrdem();
        String getNomeServico();
        Integer getIdSetor();
        String getNomeSetor();
        Boolean getSetorAtivo();
    }

    @org.springframework.data.jpa.repository.Query("""
            select s.idServico as idServico, s.ordem as ordem, s.nomeServico as nomeServico,
                   setor.idSetor as idSetor, setor.nome as nomeSetor, setor.ativo as setorAtivo
            from Servico s left join s.setor setor
            where s.ativo = true
            order by s.ordem, s.idServico
            """)
    java.util.List<ConfiguracaoEtapa> findConfiguracaoRoteiro();
}
