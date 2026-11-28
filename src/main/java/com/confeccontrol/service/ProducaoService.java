package com.confeccontrol.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import com.confeccontrol.dto.request.ProducaoRequestDTO;
import com.confeccontrol.dto.request.FinalizacaoProducaoRequestDTO;
import com.confeccontrol.dto.request.EncerramentoPerdaTotalRequestDTO;
import com.confeccontrol.dto.response.ProducaoResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ProducaoMapper;
import com.confeccontrol.model.Produto;
import com.confeccontrol.model.ItemPedido;
import com.confeccontrol.model.Producao;
import com.confeccontrol.model.StatusProducaoServico;
import com.confeccontrol.repository.ProdutoRepository;
import com.confeccontrol.repository.ItemPedidoRepository;
import com.confeccontrol.repository.ProducaoRepository;
import com.confeccontrol.repository.ProducaoServicoRepository;

@Service
public class ProducaoService {

    private final ProducaoRepository repository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProducaoMapper producaoMapper;
    private final ConsumoProducaoService consumoService;
    private final EntradaProducaoService entradaService;
    private final CongelamentoRoteiroService roteiroService;
    private final ProducaoServicoRepository etapas;

    public ProducaoService(
            ProducaoRepository repository,
            ProdutoRepository produtoRepository,
            ItemPedidoRepository itemPedidoRepository,
            ProducaoMapper producaoMapper, ConsumoProducaoService consumoService,
            EntradaProducaoService entradaService, CongelamentoRoteiroService roteiroService,
            ProducaoServicoRepository etapas) {

        this.repository = repository;
        this.produtoRepository = produtoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.producaoMapper = producaoMapper;
        this.consumoService = consumoService;
        this.entradaService = entradaService;
        this.roteiroService = roteiroService;
        this.etapas = etapas;
    }

    public List<ProducaoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(producaoMapper::toResponse)
                .toList();
    }

    public ProducaoResponseDTO buscarPorId(Integer id) {
        return producaoMapper.toResponse(
                buscarEntidadePorId(id));
    }

    // A soma deve enxergar commits ocorridos durante a espera pelo lock do item.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoResponseDTO salvar(ProducaoRequestDTO dto) {

        validarDados(dto);
        if (!"PLANEJADA".equals(dto.getStatus())) {
            throw new BusinessException("Uma nova produção deve ser criada com status PLANEJADA.");
        }
        validarEstado(dto, true);
        Produto produto = buscarProdutoPorId(dto.getIdProduto());
        ItemPedido itemPedido = resolverItemPedido(dto, null);

        Producao producao = producaoMapper.toEntity(dto, produto, itemPedido);
        Producao producaoSalva = repository.save(producao);

        return producaoMapper.toResponse(producaoSalva);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoResponseDTO atualizar(
            Integer id,
            ProducaoRequestDTO dto) {

        Producao producao = buscarEntidadePorIdComLock(id);
        dto.setStatus(normalizar(dto.getStatus()));
        dto.setOrigem(normalizar(dto.getOrigem()));
        String anterior = normalizar(producao.getStatus());
        if ("PLANEJADA".equals(anterior) && "EM_ANDAMENTO".equals(dto.getStatus())) {
            throw new BusinessException("Para iniciar a produção, utilize POST /producoes/{id}/iniciar.");
        }
        if ("EM_ANDAMENTO".equals(anterior) && "FINALIZADA".equals(dto.getStatus())) {
            throw new BusinessException("Para finalizar a produção, utilize POST /producoes/{id}/finalizar.");
        }
        if ("EM_ANDAMENTO".equals(anterior) && "PERDA_TOTAL".equals(dto.getStatus())) {
            throw new BusinessException("Para encerrar por perda total, utilize POST /producoes/{id}/encerrar-perda-total.");
        }
        validarTransicao(anterior, dto.getStatus());
        if (Set.of("FINALIZADA", "CANCELADA", "PERDA_TOTAL").contains(anterior)) {
            if (!mesmoPlanejamento(producao, dto)
                    || !Objects.equals(producao.getQuantidadeProduzida(), dto.getQuantidadeProduzida())
                    || !Objects.equals(producao.getDataFim(), dto.getDataFim())) {
                throw new BusinessException("Produção " + anterior.toLowerCase(Locale.ROOT) + " não pode ser alterada.");
            }
            return producaoMapper.toResponse(producao);
        }
        if (("EM_ANDAMENTO".equals(anterior) || "CANCELADA".equals(dto.getStatus()))
                && !mesmoPlanejamento(producao, dto)) {
            throw new BusinessException("Dados de planejamento não podem ser alterados após o início da produção.");
        }
        validarDados(dto);
        validarEstado(dto, false);
        Produto produto = buscarProdutoPorId(dto.getIdProduto());
        ItemPedido itemPedido = resolverItemPedido(dto, id);

        producaoMapper.updateEntity(producao, dto, produto, itemPedido);

        Producao producaoAtualizada = repository.save(producao);

        return producaoMapper.toResponse(producaoAtualizada);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoResponseDTO iniciar(Integer id) {
        Producao producao = buscarEntidadePorIdComLock(id);
        String status = normalizar(producao.getStatus());
        if ("EM_ANDAMENTO".equals(status)) {
            consumoService.validarConsumoRegistrado(producao);
            return producaoMapper.toResponse(producao);
        }
        if (!"PLANEJADA".equals(status)) {
            throw new BusinessException("Somente uma produção PLANEJADA pode ser iniciada.");
        }
        ProducaoRequestDTO dados = new ProducaoRequestDTO();
        dados.setIdProduto(producao.getProduto() == null ? null : producao.getProduto().getIdProduto());
        dados.setIdItemPedido(producao.getItemPedido() == null ? null : producao.getItemPedido().getIdItemPedido());
        dados.setOrigem(producao.getOrigem());
        dados.setStatus(status);
        dados.setQuantidadePlanejada(producao.getQuantidadePlanejada());
        dados.setQuantidadeProduzida(producao.getQuantidadeProduzida());
        dados.setDataInicio(producao.getDataInicio());
        dados.setDataFim(producao.getDataFim());
        validarDados(dados);
        validarEstado(dados, false);
        if (producao.getItemPedido() != null && (producao.getItemPedido().getProduto() == null
                || !Objects.equals(dados.getIdProduto(), producao.getItemPedido().getProduto().getIdProduto()))) {
            throw new BusinessException("O produto da produção deve ser o mesmo produto do item do pedido.");
        }
        var etapasPreparadas = roteiroService.preparar(producao);
        consumoService.validarNaoConsumida(producao);
        producao.setFichaTecnica(consumoService.consumir(producao));
        roteiroService.congelar(producao, etapasPreparadas);
        producao.setStatus("EM_ANDAMENTO");
        repository.flush();
        return producaoMapper.toResponse(producao);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoResponseDTO finalizar(Integer id, FinalizacaoProducaoRequestDTO dto) {
        Producao producao = buscarEntidadePorIdComLock(id);
        String status = normalizar(producao.getStatus());
        if (!Set.of("EM_ANDAMENTO", "FINALIZADA").contains(status)) {
            throw new BusinessException("Somente uma produção EM_ANDAMENTO pode ser finalizada.");
        }
        validarEstruturaFinalizacao(producao);
        Integer quantidadeFinal = producao.isRoteiroCongelado()
                ? quantidadeAprovadaFinal(producao, false) : dto.getQuantidadeProduzida();
        if (producao.isRoteiroCongelado() && quantidadeFinal == 0) {
            throw new BusinessException("Produção com perda total deve usar POST /producoes/{id}/encerrar-perda-total, sem entrada de estoque.");
        }
        if (producao.isRoteiroCongelado() && !Objects.equals(dto.getQuantidadeProduzida(), quantidadeFinal)) {
            throw new BusinessException("A quantidade produzida deve corresponder à quantidade aprovada na última etapa.");
        }
        if (dto.getQuantidadeProduzida() == null || dto.getQuantidadeProduzida() <= 0
                || dto.getQuantidadeProduzida() > producao.getQuantidadePlanejada()) {
            throw new BusinessException("A quantidade produzida deve ser positiva e não pode superar a planejada.");
        }
        if (dto.getDataFim() == null || (producao.getDataInicio() != null
                && dto.getDataFim().isBefore(producao.getDataInicio()))) {
            throw new BusinessException("A data de fim é obrigatória e não pode ser anterior à data de início.");
        }
        if ("FINALIZADA".equals(status)) {
            entradaService.validarRegistrada(producao);
            if (!Objects.equals(dto.getQuantidadeProduzida(), producao.getQuantidadeProduzida())
                    || !Objects.equals(dto.getDataFim(), producao.getDataFim())) {
                throw new BusinessException("A finalização registrada não pode ter quantidade ou data alteradas.");
            }
            return producaoMapper.toResponse(producao);
        }
        entradaService.validarNaoRegistrada(producao);
        if (producao.getDataFim() != null) {
            throw new BusinessException("Produção em andamento possui data de fim inconsistente.");
        }
        consumoService.validarConsumoRegistrado(producao);
        entradaService.registrar(producao, quantidadeFinal, dto.getDataFim());
        producao.setQuantidadeProduzida(quantidadeFinal);
        producao.setDataFim(dto.getDataFim());
        producao.setStatus("FINALIZADA");
        repository.flush();
        return producaoMapper.toResponse(producao);
    }

    /** Encerramento explícito, sem fabricar etapas concluídas ou produtos. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ProducaoResponseDTO encerrarPorPerdaTotal(Integer id, EncerramentoPerdaTotalRequestDTO dto) {
        Producao producao = buscarEntidadePorIdComLock(id);
        String status = normalizar(producao.getStatus());
        if (!Set.of("EM_ANDAMENTO", "PERDA_TOTAL").contains(status) || !producao.isRoteiroCongelado())
            throw new BusinessException("Encerramento por perda total exige produção operacional em andamento.");
        // Repeticao confirma o resultado terminal; nao reexecuta validacoes de elegibilidade.
        if ("PERDA_TOTAL".equals(status)) {
            if (dto == null || dto.dataFim() == null || producao.getDataFim() == null
                    || !Objects.equals(producao.getQuantidadeProduzida(), 0)
                    || !Objects.equals(producao.getDataFim(), dto.dataFim()))
                throw new BusinessException("O encerramento registrado não pode ser alterado.");
            entradaService.validarNaoRegistrada(producao);
            return producaoMapper.toResponse(producao);
        }
        validarEstruturaFinalizacao(producao);
        if (quantidadeAprovadaFinal(producao, true) != 0)
            throw new BusinessException("Encerramento exige perda total registrada em uma etapa concluída.");
        if (dto == null || dto.dataFim() == null || dto.dataFim().isBefore(producao.getDataInicio()))
            throw new BusinessException("A data de fim é obrigatória e não pode ser anterior à data de início.");
        entradaService.validarNaoRegistrada(producao);
        if (producao.getDataFim() != null)
            throw new BusinessException("Produção em andamento possui data de fim inconsistente.");
        consumoService.validarConsumoRegistrado(producao);
        producao.setQuantidadeProduzida(0);
        producao.setDataFim(dto.dataFim());
        producao.setStatus("PERDA_TOTAL");
        repository.flush();
        return producaoMapper.toResponse(producao);
    }

    /** Leitura histórica somente depois do lock da produção, compartilhado com as operações. */
    private Integer quantidadeAprovadaFinal(Producao producao, boolean encerramentoPorPerdaTotal) {
        var roteiro = etapas.findByProducao_IdProducaoOrderByOrdemExecucao(producao.getIdProducao());
        if (roteiro.isEmpty()) throw new BusinessException("Produção com roteiro congelado vazio não pode ser finalizada.");
        Integer ordemAnterior = null;
        Integer recebidaEsperada = producao.getQuantidadePlanejada();
        java.time.LocalDateTime conclusaoAnterior = null;
        boolean primeiraPosterior = true;
        for (var etapa : roteiro) {
            if (etapa.getOrdemExecucao() == null || etapa.getOrdemExecucao() <= 0
                    || ordemAnterior != null && etapa.getOrdemExecucao() <= ordemAnterior
                    || etapa.getSetor() == null || etapa.getServico() == null
                    || !snapshotValido(etapa.getNomeServicoSnapshot()) || !snapshotValido(etapa.getNomeSetorSnapshot()))
                throw new BusinessException("Roteiro congelado possui sequência ou fotografia inconsistente.");
            if (recebidaEsperada == 0) {
                if (!encerramentoPorPerdaTotal)
                    throw new BusinessException("Perda total antes da última etapa exige POST /producoes/{id}/encerrar-perda-total. Etapas posteriores não serão concluídas automaticamente.");
                if (etapa.getStatusOperacional() != StatusProducaoServico.PENDENTE
                        || etapa.getDataHoraInicio() != null || etapa.getDataHoraFim() != null
                        || etapa.getQuantidadeProcessada() != null || etapa.getQuantidadePerdida() != null
                        || etapa.getUsuarioInicio() != null || etapa.getUsuarioConclusao() != null
                        || etapa.getFuncionarioInicio() != null || etapa.getFuncionarioConclusao() != null
                        || (primeiraPosterior && !Objects.equals(etapa.getQuantidadeRecebida(), 0))
                        || (etapa.getQuantidadeRecebida() != null && etapa.getQuantidadeRecebida() != 0))
                    throw new BusinessException("Etapas posteriores à perda total possuem dados operacionais inconsistentes.");
                primeiraPosterior = false;
                ordemAnterior = etapa.getOrdemExecucao();
                continue;
            }
            if (etapa.getStatusOperacional() != StatusProducaoServico.CONCLUIDA)
                throw new BusinessException("Todas as etapas operacionais devem estar CONCLUIDAS antes da finalização.");
            Integer recebida = etapa.getQuantidadeRecebida();
            Integer processada = etapa.getQuantidadeProcessada();
            Integer perdida = etapa.getQuantidadePerdida();
            if (!Objects.equals(recebidaEsperada, recebida) || recebida == null || recebida <= 0
                    || !Objects.equals(recebida, processada) || perdida == null || perdida < 0 || perdida > processada)
                throw new BusinessException("Roteiro congelado possui quantidades operacionais inconsistentes.");
            if (etapa.getDataHoraInicio() == null || etapa.getDataHoraFim() == null
                    || etapa.getDataHoraFim().isBefore(etapa.getDataHoraInicio())
                    || conclusaoAnterior != null && etapa.getDataHoraInicio().isBefore(conclusaoAnterior))
                throw new BusinessException("Roteiro congelado possui horários operacionais inconsistentes.");
            recebidaEsperada = etapa.getQuantidadeAprovada();
            ordemAnterior = etapa.getOrdemExecucao();
            conclusaoAnterior = etapa.getDataHoraFim();
        }
        return recebidaEsperada;
    }

    private boolean snapshotValido(String nome) { return nome != null && !nome.isBlank() && nome.length() <= 100; }

    private void validarEstruturaFinalizacao(Producao p) {
        String origem = normalizar(p.getOrigem());
        if (p.getProduto() == null || p.getProduto().getIdProduto() == null
                || p.getDataInicio() == null
                || p.getQuantidadePlanejada() == null || p.getQuantidadePlanejada() <= 0
                || p.getQuantidadeProduzida() == null || p.getQuantidadeProduzida() < 0
                || p.getQuantidadeProduzida() > p.getQuantidadePlanejada()
                || !Set.of("PEDIDO", "ESTOQUE").contains(origem)
                || ("ESTOQUE".equals(origem) && p.getItemPedido() != null)
                || ("PEDIDO".equals(origem) && (p.getItemPedido() == null
                    || p.getItemPedido().getProduto() == null
                    || !Objects.equals(p.getProduto().getIdProduto(), p.getItemPedido().getProduto().getIdProduto())))) {
            throw new BusinessException("Produção sem dados estruturais consistentes para finalização.");
        }
    }

    @Transactional
    public void excluir(Integer id) {

        Producao producao = buscarEntidadePorIdComLock(id);
        String status = normalizar(producao.getStatus());
        if (!"PLANEJADA".equals(status)) {
            String descricao = "EM_ANDAMENTO".equals(status) ? "em andamento" : status.toLowerCase(Locale.ROOT);
            throw new BusinessException("Produção " + descricao + " não pode ser excluída.");
        }

        try {
            repository.delete(producao);
            repository.flush();

        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir a produção, pois existem registros vinculados.");
        }
    }

    private Producao buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produção não encontrada com o id: " + id));
    }

    private Producao buscarEntidadePorIdComLock(Integer id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produção não encontrada com o id: " + id));
    }

    private void validarTransicao(String anterior, String novo) {
        boolean permitida = switch (anterior) {
            case "PLANEJADA" -> Set.of("PLANEJADA", "EM_ANDAMENTO", "CANCELADA").contains(novo);
            case "EM_ANDAMENTO" -> Set.of("EM_ANDAMENTO", "FINALIZADA").contains(novo);
            case "FINALIZADA", "CANCELADA", "PERDA_TOTAL" -> anterior.equals(novo);
            default -> false;
        };
        if (!permitida) {
            throw new BusinessException("Transição de status inválida: " + anterior + " -> " + novo + ".");
        }
    }

    private boolean mesmoPlanejamento(Producao atual, ProducaoRequestDTO dto) {
        return Objects.equals(atual.getProduto() == null ? null : atual.getProduto().getIdProduto(), dto.getIdProduto())
                && Objects.equals(normalizar(atual.getOrigem()), dto.getOrigem())
                && Objects.equals(atual.getItemPedido() == null ? null : atual.getItemPedido().getIdItemPedido(), dto.getIdItemPedido())
                && Objects.equals(atual.getQuantidadePlanejada(), dto.getQuantidadePlanejada())
                && Objects.equals(atual.getDataInicio(), dto.getDataInicio());
    }

    private void validarEstado(ProducaoRequestDTO dto, boolean criacao) {
        switch (dto.getStatus()) {
            case "PLANEJADA" -> {
                if (dto.getQuantidadeProduzida() != 0) {
                    throw new BusinessException(criacao
                            ? "Uma produção planejada deve iniciar com quantidade produzida igual a zero."
                            : "Uma produção planejada deve possuir quantidade produzida igual a zero.");
                }
                if (dto.getDataFim() != null) {
                    throw new BusinessException("Uma produção planejada não pode possuir data de fim.");
                }
            }
            case "EM_ANDAMENTO" -> {
                if (dto.getDataFim() != null) {
                    throw new BusinessException("Uma produção em andamento não pode possuir data de fim.");
                }
            }
            case "FINALIZADA" -> {
                if (dto.getQuantidadeProduzida() == 0) {
                    throw new BusinessException("Uma produção finalizada deve possuir quantidade produzida maior que zero.");
                }
                if (dto.getDataFim() == null) {
                    throw new BusinessException("Uma produção finalizada deve possuir data de fim.");
                }
            }
            case "CANCELADA" -> {
                if (dto.getQuantidadeProduzida() != 0) {
                    throw new BusinessException("Uma produção cancelada deve possuir quantidade produzida igual a zero.");
                }
                if (dto.getDataFim() != null) {
                    throw new BusinessException("Uma produção cancelada não pode possuir data de fim.");
                }
            }
        }
    }

    private Produto buscarProdutoPorId(Integer idProduto) {
        return produtoRepository.findById(idProduto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não encontrado com o id: " + idProduto));
    }

    private void validarDados(ProducaoRequestDTO dto) {
        String origem = normalizar(dto.getOrigem());
        if (!Set.of("PEDIDO", "ESTOQUE").contains(origem)) {
            throw new BusinessException("Origem da produção inválida. Use PEDIDO ou ESTOQUE.");
        }
        if ("PEDIDO".equals(origem) && dto.getIdItemPedido() == null) {
            throw new BusinessException("Produção de origem PEDIDO deve possuir um item de pedido.");
        }
        if ("ESTOQUE".equals(origem) && dto.getIdItemPedido() != null) {
            throw new BusinessException("Produção de origem ESTOQUE não deve possuir item de pedido.");
        }
        String status = normalizar(dto.getStatus());
        if (!Set.of("PLANEJADA", "EM_ANDAMENTO", "FINALIZADA", "CANCELADA", "PERDA_TOTAL").contains(status)) {
            throw new BusinessException(
                    "Status da produção inválido. Use PLANEJADA, EM_ANDAMENTO, FINALIZADA, CANCELADA ou PERDA_TOTAL.");
        }
        if (dto.getIdProduto() == null) {
            throw new BusinessException("O produto é obrigatório.");
        }
        if (dto.getQuantidadePlanejada() == null || dto.getQuantidadePlanejada() <= 0) {
            throw new BusinessException("A quantidade planejada deve ser maior que zero.");
        }
        if (dto.getQuantidadeProduzida() == null || dto.getQuantidadeProduzida() < 0) {
            throw new BusinessException("A quantidade produzida deve ser informada e não pode ser negativa.");
        }
        if (dto.getQuantidadeProduzida() > dto.getQuantidadePlanejada()) {
            throw new BusinessException(
                    "A quantidade produzida não pode ser maior que a quantidade planejada.");
        }
        if (dto.getDataInicio() == null) {
            throw new BusinessException("A data de início é obrigatória.");
        }
        if (dto.getDataFim() != null && dto.getDataFim().isBefore(dto.getDataInicio())) {
            throw new BusinessException("A data de fim não pode ser anterior à data de início.");
        }
        dto.setOrigem(origem);
        dto.setStatus(status);
    }

    private ItemPedido resolverItemPedido(ProducaoRequestDTO dto, Integer idAtual) {
        if (dto.getIdItemPedido() == null) {
            return null;
        }
        ItemPedido item = itemPedidoRepository.findByIdForUpdate(dto.getIdItemPedido())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item do pedido não encontrado com o id: " + dto.getIdItemPedido()));
        if (item.getProduto() == null
                || !Objects.equals(item.getProduto().getIdProduto(), dto.getIdProduto())) {
            throw new BusinessException("O produto da produção deve ser o mesmo produto do item do pedido.");
        }
        // Cancelar libera a demanda e não depende da disponibilidade atual.
        if ("CANCELADA".equals(dto.getStatus())) {
            return item;
        }
        long quantidadeJaPlanejada = 0;
        for (Producao outra : repository.findByItemPedido_IdItemPedido(item.getIdItemPedido())) {
            if ((idAtual != null && Objects.equals(idAtual, outra.getIdProducao()))
                    || "CANCELADA".equals(normalizar(outra.getStatus()))) {
                continue;
            }
            if (outra.getQuantidadePlanejada() == null || outra.getQuantidadePlanejada() <= 0) {
                throw new BusinessException("Produção vinculada ao item exige saneamento da quantidade planejada.");
            }
            quantidadeJaPlanejada += outra.getQuantidadePlanejada();
        }
        if (item.getQuantidade() == null || item.getQuantidade() <= 0) {
            throw new BusinessException("O item do pedido possui quantidade inválida.");
        }
        if (dto.getQuantidadePlanejada() > item.getQuantidade() - quantidadeJaPlanejada) {
            throw new BusinessException("A quantidade planejada excede a quantidade restante do item do pedido.");
        }
        return item;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
