package com.confeccontrol.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.ConclusaoEtapaRequestDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ProducaoServicoMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;
import com.confeccontrol.security.AutorizacaoOperacional;


@Service
public class OperacaoEtapaService {
    private final ProducaoRepository producoes;
    private final ProducaoServicoRepository etapas;
    private final AutorizacaoOperacional autorizacao;
    private final ProducaoServicoMapper mapper;
    private final ProducaoService finalizacao;

    public OperacaoEtapaService(ProducaoRepository producoes, ProducaoServicoRepository etapas,
            AutorizacaoOperacional autorizacao, ProducaoServicoMapper mapper, ProducaoService finalizacao) {
        this.producoes = producoes; this.etapas = etapas; this.autorizacao = autorizacao; this.mapper = mapper;
        this.finalizacao = finalizacao;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoServicoResponseDTO iniciar(Integer id) {
        var roteiro = bloquearRoteiro(id);
        var etapa = encontrar(roteiro, id);
        var contexto = autorizacao.identificar();
        contexto.exigirSetor(etapa.getSetor() == null ? null : etapa.getSetor().getIdSetor());
        validarRoteiro(roteiro);
        if (etapa.getStatusOperacional() != StatusProducaoServico.PENDENTE)
            throw new BusinessException("Somente uma etapa PENDENTE pode ser iniciada.");
        if (roteiro.stream().anyMatch(e -> e.getStatusOperacional() == StatusProducaoServico.EM_ANDAMENTO))
            throw new BusinessException("Já existe etapa EM_ANDAMENTO nesta produção.");
        int indice = roteiro.indexOf(etapa);
        for (int i = 0; i < indice; i++) {
            if (roteiro.get(i).getStatusOperacional() != StatusProducaoServico.CONCLUIDA)
                throw new BusinessException("Conclua as etapas anteriores antes de iniciar esta etapa.");
        }
        for (int i = indice + 1; i < roteiro.size(); i++) {
            if (roteiro.get(i).getStatusOperacional() != StatusProducaoServico.PENDENTE)
                throw new BusinessException("Roteiro possui etapas posteriores fora da ordem operacional.");
        }
        Integer recebida = indice == 0 ? etapa.getProducao().getQuantidadePlanejada()
                : roteiro.get(indice - 1).getQuantidadeAprovada();
        if (recebida == null || recebida <= 0)
            throw new BusinessException("Etapa sem quantidade positiva disponível. Perda total bloqueia o início das etapas seguintes.");
        if (etapa.getQuantidadeRecebida() != null && !recebida.equals(etapa.getQuantidadeRecebida()))
            throw new BusinessException("Quantidade recebida inconsistente com o roteiro.");
        if (etapa.getDataHoraInicio() != null || etapa.getDataHoraFim() != null
                || etapa.getQuantidadeProcessada() != null || etapa.getQuantidadePerdida() != null)
            throw new BusinessException("Etapa pendente possui dados operacionais inconsistentes.");
        var autor = contexto.autor();
        etapa.setQuantidadeRecebida(recebida);
        etapa.setStatusOperacional(StatusProducaoServico.EM_ANDAMENTO);
        etapa.setDataHoraInicio(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        etapa.setUsuarioInicio(autor);
        etapas.flush();
        return mapper.toResponse(etapa);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoServicoResponseDTO concluir(Integer id, ConclusaoEtapaRequestDTO dto) {
        var roteiro = bloquearRoteiro(id);
        var etapa = encontrar(roteiro, id);
        var contexto = autorizacao.identificar();
        contexto.exigirSetor(etapa.getSetor() == null ? null : etapa.getSetor().getIdSetor());
        validarRoteiro(roteiro);
        if (etapa.getStatusOperacional() != StatusProducaoServico.EM_ANDAMENTO)
            throw new BusinessException("Somente uma etapa EM_ANDAMENTO pode ser concluída.");
        int indice = roteiro.indexOf(etapa);
        for (int i = 0; i < roteiro.size(); i++) {
            if (i < indice && roteiro.get(i).getStatusOperacional() != StatusProducaoServico.CONCLUIDA
                    || i > indice && roteiro.get(i).getStatusOperacional() != StatusProducaoServico.PENDENTE)
                throw new BusinessException("Roteiro possui etapas fora da ordem operacional.");
        }
        Integer esperada = indice == 0 ? etapa.getProducao().getQuantidadePlanejada()
                : roteiro.get(indice - 1).getQuantidadeAprovada();
        if (esperada == null || esperada <= 0 || !esperada.equals(etapa.getQuantidadeRecebida())
                || etapa.getDataHoraInicio() == null || etapa.getDataHoraFim() != null
                || etapa.getQuantidadeProcessada() != null || etapa.getQuantidadePerdida() != null)
            throw new BusinessException("Etapa em andamento possui dados operacionais inconsistentes.");
        if (dto == null || dto.quantidadeProcessada() == null || dto.quantidadePerdida() == null)
            throw new BusinessException("Informe as quantidades processada e perdida.");
        if (!esperada.equals(dto.quantidadeProcessada()))
            throw new BusinessException("O processamento deve ser integral: quantidade processada igual à recebida.");
        if (dto.quantidadePerdida() < 0 || dto.quantidadePerdida() > dto.quantidadeProcessada())
            throw new BusinessException("A perda deve estar entre zero e a quantidade processada.");
        int aprovada = dto.quantidadeProcessada() - dto.quantidadePerdida();
        var proxima = indice + 1 < roteiro.size() ? roteiro.get(indice + 1) : null;
        if (proxima != null && proxima.getQuantidadeRecebida() != null
                && !Objects.equals(proxima.getQuantidadeRecebida(), aprovada))
            throw new BusinessException("Próxima etapa possui quantidade recebida inconsistente.");
        var autor = contexto.autor();
        etapa.setQuantidadeProcessada(dto.quantidadeProcessada());
        etapa.setQuantidadePerdida(dto.quantidadePerdida());
        etapa.setDataHoraFim(LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS));
        etapa.setStatusOperacional(StatusProducaoServico.CONCLUIDA);
        etapa.setUsuarioConclusao(autor);
        if (proxima != null) proxima.setQuantidadeRecebida(aprovada);
        etapas.flush();
        // Usa o roteiro congelado, inclusive o histórico, sob o mesmo lock e transação.
        // Perda total mantém o encerramento explícito existente, sem entrada de estoque.
        if (proxima == null && aprovada > 0) {
            var fim = new com.confeccontrol.dto.request.FinalizacaoProducaoRequestDTO();
            fim.setQuantidadeProduzida(aprovada);
            fim.setDataFim(etapa.getDataHoraFim().toLocalDate());
            finalizacao.finalizar(etapa.getProducao().getIdProducao(), fim);
        }
        return mapper.toResponse(etapa);
    }

    /** Apenas consulta escalar antes do lock; nenhuma entidade é carregada previamente. */
    private List<ProducaoServico> bloquearRoteiro(Integer id) {
        Integer producaoId = etapas.findProducaoIdById(id).orElseThrow(() -> naoEncontrada(id));
        var producao = producoes.findByIdForUpdate(producaoId).orElseThrow(() ->
                new ResourceNotFoundException("Produção não encontrada com o id: " + producaoId));
        var roteiro = etapas.findByProducao_IdProducaoOrderByOrdemExecucao(producaoId);
        encontrar(roteiro, id); // Confirma vínculo novamente após eventual espera pelo lock.
        return roteiro;
    }

    private void validarRoteiro(List<ProducaoServico> roteiro) {
        var producao = roteiro.get(0).getProducao();
        if (!producao.isRoteiroCongelado() || !"EM_ANDAMENTO".equals(producao.getStatus()))
            throw new BusinessException("Operação exige produção EM_ANDAMENTO com roteiro congelado.");
        Integer anterior = null;
        for (var e : roteiro) {
            if (e.getOrdemExecucao() == null || e.getOrdemExecucao() <= 0
                    || anterior != null && e.getOrdemExecucao() <= anterior
                    || e.getStatusOperacional() == null || e.getSetor() == null
                    || e.getNomeServicoSnapshot() == null || e.getNomeSetorSnapshot() == null)
                throw new BusinessException("Etapa sem fotografia de roteiro congelado consistente.");
            anterior = e.getOrdemExecucao();
        }
    }

    private ProducaoServico encontrar(List<ProducaoServico> roteiro, Integer id) {
        return roteiro.stream().filter(e -> id.equals(e.getIdProducaoServico())).findFirst()
                .orElseThrow(() -> naoEncontrada(id));
    }
    private ResourceNotFoundException naoEncontrada(Integer id) {
        return new ResourceNotFoundException("Etapa da produção não encontrada com o id: " + id);
    }
}
