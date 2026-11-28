package com.confeccontrol.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeSet;
import java.util.Objects;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import com.confeccontrol.dto.request.ContaReceberRequestDTO;
import com.confeccontrol.dto.response.ContaReceberResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.ContaReceberMapper;
import com.confeccontrol.model.ContaReceber;
import com.confeccontrol.model.Pedido;
import com.confeccontrol.repository.ContaReceberRepository;
import com.confeccontrol.repository.PedidoRepository;

@Service
public class ContaReceberService {
    private final ContaReceberRepository repository;
    private final PedidoRepository pedidoRepository;
    private final ContaReceberMapper mapper;
    private final com.confeccontrol.repository.RecebimentoContaRepository recebimentos;

    public ContaReceberService(ContaReceberRepository repository, PedidoRepository pedidoRepository,
            ContaReceberMapper mapper, com.confeccontrol.repository.RecebimentoContaRepository recebimentos) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
        this.mapper = mapper;
        this.recebimentos = recebimentos;
    }

    public List<ContaReceberResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public ContaReceberResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    public List<ContaReceberResponseDTO> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        return repository.findByPedido_Cliente_NomeContainingIgnoreCase(termo.trim())
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ContaReceberResponseDTO salvar(ContaReceberRequestDTO dto) {
        if (!"PENDENTE".equals(PedidoRegras.status(dto.getStatus()))) throw new BusinessException("Novas contas devem ser pendentes; recebimentos exigem registro próprio.");
        Pedido pedido = bloquearPedido(dto.getIdPedido());
        if (finalizado(pedido)) throw new BusinessException("A conta de pedido finalizado é criada exclusivamente pela finalização.");
        ContaReceber conta = mapper.toEntity(dto, pedido);
        return mapper.toResponse(repository.save(conta));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ContaReceberResponseDTO atualizar(Integer id, ContaReceberRequestDTO dto) {
        Integer origem = repository.findPedidoId(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        Map<Integer,Pedido> pais = new HashMap<>();
        for (Integer parent : new TreeSet<>(List.of(origem, dto.getIdPedido()))) pais.put(parent, bloquearPedido(parent));
        ContaReceber conta = repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        if (recebimentos.findByConta_IdContaReceber(id).isPresent()) throw new BusinessException("Conta com recebimento registrado não pode ser alterada.");
        if (!"PENDENTE".equals(PedidoRegras.status(conta.getStatus()))) throw new BusinessException("Conta histórica não pendente não pode ser alterada.");
        if (!Objects.equals(conta.getStatus(), dto.getStatus())) throw new BusinessException("A situação financeira não pode ser alterada por este endpoint.");
        if (!Objects.equals(conta.getPedido().getIdPedido(), origem)) throw new BusinessException("A conta mudou. Atualize os dados.");
        Pedido pedido = pais.get(dto.getIdPedido());
        if ((finalizado(pais.get(origem)) || finalizado(pedido)) && (!Objects.equals(origem, dto.getIdPedido())
            || !Objects.equals(conta.getValor(), dto.getValor()) || !Objects.equals(conta.getFormaPagamento(), dto.getFormaPagamento())
            || !Objects.equals(conta.getDataVencimento(), dto.getDataVencimento())))
            throw new BusinessException("Dados comerciais da conta de pedido finalizado não podem ser alterados. A situação de pagamento pode ser atualizada.");
        mapper.updateEntity(conta, dto, pedido);
        return mapper.toResponse(repository.save(conta));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        Integer origem = repository.findPedidoId(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        Pedido pedido = bloquearPedido(origem);
        ContaReceber conta = repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        if (recebimentos.findByConta_IdContaReceber(id).isPresent()) throw new BusinessException("Conta com recebimento registrado não pode ser excluída.");
        if (!"PENDENTE".equals(PedidoRegras.status(conta.getStatus()))) throw new BusinessException("Conta histórica não pendente não pode ser excluída.");
        if (!Objects.equals(conta.getPedido().getIdPedido(), origem)) throw new BusinessException("A conta mudou. Atualize os dados.");
        if (finalizado(pedido)) throw new BusinessException("A conta de pedido finalizado não pode ser excluída.");
        try {
            repository.delete(conta);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir a conta a receber, pois existem registros vinculados.");
        }
    }

    private ContaReceber buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conta a receber não encontrada com o id: " + id));
    }

    private Pedido buscarPedidoPorId(Integer idPedido) {
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido não encontrado com o id: " + idPedido));
    }
    private Pedido bloquearPedido(Integer id) {
        return pedidoRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com o id: " + id));
    }
    private boolean finalizado(Pedido pedido) { return "FINALIZADO".equals(PedidoRegras.status(pedido.getStatus())); }
}
