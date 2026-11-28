package com.confeccontrol.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.model.Producao;
import com.confeccontrol.model.ProducaoServico;
import com.confeccontrol.model.StatusProducaoServico;
import com.confeccontrol.repository.ProducaoServicoRepository;
import com.confeccontrol.repository.ServicoRepository;
import com.confeccontrol.repository.SetorRepository;

/** Usado somente pelo início macro, após adquirir o lock pessimista da produção. */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class CongelamentoRoteiroService {
    private final ServicoRepository servicos;
    private final SetorRepository setores;
    private final ProducaoServicoRepository etapas;

    public CongelamentoRoteiroService(ServicoRepository servicos, SetorRepository setores,
            ProducaoServicoRepository etapas) {
        this.servicos = servicos;
        this.setores = setores;
        this.etapas = etapas;
    }

    /** Valida toda a fotografia antes de qualquer efeito de consumo ou persistência. */
    public List<ProducaoServico> preparar(Producao producao) {
        if (producao.isRoteiroCongelado()) return List.of();
        if (etapas.existsByProducao_IdProducao(producao.getIdProducao())) {
            throw new BusinessException("Produção possui etapas legadas. O roteiro não pode ser congelado automaticamente.");
        }
        var configuracao = servicos.findConfiguracaoRoteiro();
        if (configuracao.isEmpty()) throw new BusinessException("Configure ao menos um serviço ativo antes de iniciar a produção.");
        var ordens = new HashSet<Integer>();
        for (var item : configuracao) {
            if (item.getOrdem() == null || item.getOrdem() <= 0)
                throw new BusinessException("O roteiro possui serviço com ordem inválida.");
            if (!ordens.add(item.getOrdem())) throw new BusinessException("O roteiro possui serviços com ordem duplicada.");
            if (item.getIdSetor() == null) throw new BusinessException("Todo serviço do roteiro deve possuir setor.");
            if (!Boolean.TRUE.equals(item.getSetorAtivo())) throw new BusinessException("O roteiro possui setor inativo.");
            validarNome(item.getNomeServico(), "serviço");
            validarNome(item.getNomeSetor(), "setor");
        }
        var resultado = new ArrayList<ProducaoServico>();
        for (var item : configuracao) {
            var etapa = new ProducaoServico();
            etapa.setProducao(producao);
            etapa.setServico(servicos.getReferenceById(item.getIdServico()));
            etapa.setOrdemExecucao(item.getOrdem());
            etapa.setSetor(setores.getReferenceById(item.getIdSetor()));
            etapa.setNomeServicoSnapshot(item.getNomeServico());
            etapa.setNomeSetorSnapshot(item.getNomeSetor());
            etapa.setStatusOperacional(StatusProducaoServico.PENDENTE);
            resultado.add(etapa);
        }
        return List.copyOf(resultado);
    }

    public void congelar(Producao producao, List<ProducaoServico> preparadas) {
        if (producao.isRoteiroCongelado()) return;
        if (preparadas.isEmpty()) throw new BusinessException("Não é possível congelar um roteiro vazio.");
        etapas.saveAllAndFlush(preparadas);
        producao.setRoteiroCongelado(true);
    }

    private void validarNome(String nome, String campo) {
        if (nome == null || nome.isBlank() || nome.length() > 100)
            throw new BusinessException("O nome do " + campo + " deve estar preenchido e ter até 100 caracteres para congelar o roteiro.");
    }
}
