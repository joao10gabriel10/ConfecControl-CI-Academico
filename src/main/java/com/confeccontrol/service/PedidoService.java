package com.confeccontrol.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.PedidoRequestDTO;
import com.confeccontrol.dto.response.PedidoResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.PedidoMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
public class PedidoService {
    private final PedidoRepository repository;
    private final ClienteRepository clienteRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final EstoqueProdutoRepository estoqueRepository;
    private final ContaReceberRepository contaReceberRepository;
    private final PedidoMapper pedidoMapper;

    public PedidoService(PedidoRepository repository, ClienteRepository clienteRepository,
            ItemPedidoRepository itemPedidoRepository, EstoqueProdutoRepository estoqueRepository,
            ContaReceberRepository contaReceberRepository, PedidoMapper pedidoMapper) {
        this.repository = repository; this.clienteRepository = clienteRepository;
        this.itemPedidoRepository = itemPedidoRepository; this.estoqueRepository = estoqueRepository;
        this.contaReceberRepository = contaReceberRepository; this.pedidoMapper = pedidoMapper;
    }
    public List<PedidoResponseDTO> listar() { return repository.findAll().stream().map(pedidoMapper::toResponse).toList(); }
    public PedidoResponseDTO buscarPorId(Integer id) { return pedidoMapper.toResponse(buscarEntidadePorId(id)); }

    /** Compatibilidade: cria somente cabeçalho aberto; não é o cadastro completo da UI. */
    @Transactional
    public PedidoResponseDTO salvar(PedidoRequestDTO dto) {
        PedidoRegras.validarCriacao(dto.getStatus());
        PedidoRegras.validarFormaPagamento(dto.getFormaPagamento());
        PedidoRegras.dinheiro(dto.getValorTotal());
        dto.setStatus(PedidoRegras.status(dto.getStatus()));
        Pedido pedido = pedidoMapper.toEntity(dto, buscarClientePorId(dto.getIdCliente()));
        return pedidoMapper.toResponse(repository.save(pedido));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PedidoResponseDTO atualizar(Integer id, PedidoRequestDTO dto) {
        Pedido pedido = buscarEntidadePorIdParaAtualizacao(id);
        if (dto.getCondicaoPagamento() == null && dto.getVencimentoAcordado() == null) {
            dto.setCondicaoPagamento(pedido.getCondicaoPagamento());
            dto.setVencimentoAcordado(pedido.getVencimentoAcordado());
        }
        String anterior = PedidoRegras.status(pedido.getStatus());
        String novo = PedidoRegras.status(dto.getStatus());
        if ("FINALIZADO".equals(anterior)) {
            if (!"FINALIZADO".equals(novo)) throw new BusinessException("Pedido finalizado não pode ser reaberto.");
            if (!mesmosDadosComerciais(pedido, dto)) throw new BusinessException("Dados comerciais de pedido finalizado não podem ser alterados.");
            return pedidoMapper.toResponse(pedido); // repetição exata: nenhum novo efeito
        }
        if (!PedidoRegras.aberto(anterior) || !(PedidoRegras.aberto(novo) || "FINALIZADO".equals(novo)))
            throw new BusinessException("Transição de situação do pedido não permitida.");
        PedidoRegras.dinheiro(dto.getValorTotal());
        if (!Objects.equals(pedido.getFormaPagamento(), dto.getFormaPagamento()))
            PedidoRegras.validarFormaPagamento(dto.getFormaPagamento());
        if (!contaReceberRepository.findByPedido_IdPedido(id).isEmpty())
            throw new BusinessException("Pedido já possui conta a receber. Confira o financeiro antes de alterar ou finalizar.");
        dto.setStatus(novo);
        pedidoMapper.updateEntity(pedido, dto, buscarClientePorId(dto.getIdCliente()));
        if ("FINALIZADO".equals(novo)) { validarCondicao(pedido); finalizarPedido(pedido); }
        return pedidoMapper.toResponse(repository.save(pedido));
    }

    private boolean mesmosDadosComerciais(Pedido p, PedidoRequestDTO dto) {
        return Objects.equals(p.getCliente() == null ? null : p.getCliente().getIdCliente(), dto.getIdCliente())
            && Objects.equals(p.getDataPedido(), dto.getDataPedido())
            && Objects.equals(p.getFormaPagamento(), dto.getFormaPagamento())
            && Objects.equals(p.getParcelas(), dto.getParcelas())
            && Objects.equals(p.getValorTotal(), dto.getValorTotal())
            && Objects.equals(p.getCondicaoPagamento(), dto.getCondicaoPagamento())
            && Objects.equals(p.getVencimentoAcordado(), dto.getVencimentoAcordado());
    }

    private void validarCondicao(Pedido pedido) {
        if (!"A_VISTA".equals(pedido.getCondicaoPagamento()) && !"A_PRAZO".equals(pedido.getCondicaoPagamento()))
            throw new BusinessException("Informe a condição de pagamento antes de finalizar.");
        if (pedido.getVencimentoAcordado() == null) throw new BusinessException("Informe o vencimento acordado antes de finalizar.");
        if (pedido.getVencimentoAcordado().isBefore(pedido.getDataPedido())) throw new BusinessException("O vencimento não pode ser anterior à data do pedido.");
        if ("A_VISTA".equals(pedido.getCondicaoPagamento()) && !pedido.getVencimentoAcordado().equals(pedido.getDataPedido()))
            throw new BusinessException("O vencimento à vista deve ser a data do pedido.");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        Pedido pedido = buscarEntidadePorIdParaAtualizacao(id);
        if (!PedidoRegras.aberto(pedido.getStatus())) throw new BusinessException("Somente pedido aberto pode ser excluído.");
        try { repository.delete(pedido); repository.flush(); }
        catch (DataIntegrityViolationException e) { throw new DatabaseException("Não é possível excluir o pedido, pois existem registros vinculados."); }
    }

    private void finalizarPedido(Pedido pedido) {
        // Todas as mutações de itens obtêm o lock do pedido antes do item.
        List<ItemPedido> itens = itemPedidoRepository.findByPedidoForUpdate(pedido.getIdPedido());
        PedidoRegras.conferirTotal(pedido.getValorTotal(), PedidoRegras.total(itens));
        Map<Integer, Long> consumo = new TreeMap<>();
        Map<Integer, String> nomes = new TreeMap<>();
        try {
            for (ItemPedido item : itens) {
                int produto = item.getProduto().getIdProduto();
                consumo.merge(produto, item.getQuantidade().longValue(), Math::addExact);
                nomes.put(produto, item.getProduto().getNome());
            }
        } catch (ArithmeticException e) { throw new BusinessException("Demanda agregada fora do limite numérico suportado."); }
        Map<Integer, EstoqueProduto> estoques = new TreeMap<>();
        for (var entry : consumo.entrySet()) {
            EstoqueProduto estoque = estoqueRepository.findByProdutoIdForUpdate(entry.getKey())
                .orElseThrow(() -> new BusinessException("Produto sem estoque cadastrado: " + nomes.get(entry.getKey())));
            if (entry.getValue() <= 0 || estoque.getQuantidadeDisponivel() == null || estoque.getQuantidadeDisponivel() < 0)
                throw new BusinessException("Produto com estoque inválido: " + nomes.get(entry.getKey()));
            if (entry.getValue() > estoque.getQuantidadeDisponivel().longValue())
                throw new BusinessException("Estoque insuficiente para o produto: " + nomes.get(entry.getKey()));
            estoques.put(entry.getKey(), estoque);
        }
        // Todos os produtos são conferidos antes da primeira baixa.
        for (var entry : consumo.entrySet()) {
            EstoqueProduto estoque = estoques.get(entry.getKey());
            estoque.setQuantidadeDisponivel(Math.toIntExact(Math.subtractExact(estoque.getQuantidadeDisponivel().longValue(), entry.getValue())));
            estoqueRepository.save(estoque);
        }
        ContaReceber conta = new ContaReceber();
        conta.setPedido(pedido); conta.setValor(pedido.getValorTotal()); conta.setFormaPagamento(pedido.getFormaPagamento());
        conta.setStatus("PENDENTE"); conta.setDataVencimento(pedido.getVencimentoAcordado());
        contaReceberRepository.save(conta);
    }

    private Pedido buscarEntidadePorId(Integer id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o id: " + id)); }
    private Pedido buscarEntidadePorIdParaAtualizacao(Integer id) { return repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o id: " + id)); }
    private Cliente buscarClientePorId(Integer id) { return clienteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o id: " + id)); }
}
