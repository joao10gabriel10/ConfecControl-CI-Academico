package com.confeccontrol.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.MovimentacaoMateriaPrimaRequestDTO;
import com.confeccontrol.dto.response.MovimentacaoMateriaPrimaResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.MovimentacaoMateriaPrimaMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
public class MovimentacaoMateriaPrimaService {

    private static final String ESTOQUE_UNIQUE = "uk_estoque_materia_prima_idMateriaPrima";
    private static final BigDecimal SALDO_MAXIMO = new BigDecimal("9999999999999999.999");

    private final MovimentacaoMateriaPrimaRepository repository;
    private final EstoqueMateriaPrimaRepository estoqueRepository;
    private final MateriaPrimaRepository materiaPrimaRepository;
    private final MovimentacaoMateriaPrimaMapper mapper;

    public MovimentacaoMateriaPrimaService(MovimentacaoMateriaPrimaRepository repository,
            EstoqueMateriaPrimaRepository estoqueRepository,
            MateriaPrimaRepository materiaPrimaRepository, MovimentacaoMateriaPrimaMapper mapper) {
        this.repository = repository;
        this.estoqueRepository = estoqueRepository;
        this.materiaPrimaRepository = materiaPrimaRepository;
        this.mapper = mapper;
    }

    public List<MovimentacaoMateriaPrimaResponseDTO> listar() {
        return repository.findAllByOrderByDataMovimentacaoDesc().stream().map(mapper::toResponse).toList();
    }

    public MovimentacaoMateriaPrimaResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Movimentação de matéria-prima não encontrada com o id: " + id)));
    }

    public List<MovimentacaoMateriaPrimaResponseDTO> listarPorMateriaPrima(Integer idMateriaPrima) {
        buscarMateriaPrima(idMateriaPrima);
        return repository.findByMateriaPrima_IdMateriaPrimaOrderByDataMovimentacaoDesc(idMateriaPrima)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public MovimentacaoMateriaPrimaResponseDTO registrar(MovimentacaoMateriaPrimaRequestDTO request) {
        MateriaPrima materiaPrima = buscarMateriaPrima(request.getIdMateriaPrima());
        String tipo = request.getTipo() == null ? "" : request.getTipo().trim().toUpperCase(Locale.ROOT);
        if (!"ENTRADA".equals(tipo) && !"SAIDA".equals(tipo)) {
            throw new BusinessException("Tipo de movimentação inválido. Use ENTRADA ou SAIDA.");
        }
        BigDecimal quantidade = validarQuantidade(request.getQuantidade());
        String observacao = request.getObservacao();
        if (observacao != null) {
            if (observacao.length() > 255) {
                throw new BusinessException("A observação deve ter no máximo 255 caracteres.");
            }
            observacao = observacao.trim();
            if (observacao.isEmpty()) {
                observacao = null;
            }
        }

        EstoqueMateriaPrima estoque = estoqueRepository
                .findByMateriaPrimaIdForUpdate(materiaPrima.getIdMateriaPrima()).orElse(null);
        boolean novoEstoque = estoque == null;
        if (novoEstoque) {
            if ("SAIDA".equals(tipo)) {
                throw new BusinessException(
                        "Não há estoque disponível para a matéria-prima: " + materiaPrima.getNome());
            }
            estoque = new EstoqueMateriaPrima();
            estoque.setMateriaPrima(materiaPrima);
        }
        BigDecimal saldo = estoque.getQuantidadeDisponivel();
        if ("SAIDA".equals(tipo) && saldo.compareTo(quantidade) < 0) {
            throw new BusinessException(
                    "Estoque insuficiente para a matéria-prima: " + materiaPrima.getNome());
        }
        BigDecimal novoSaldo = "ENTRADA".equals(tipo) ? saldo.add(quantidade) : saldo.subtract(quantidade);
        if (novoSaldo.compareTo(SALDO_MAXIMO) > 0) {
            throw new BusinessException("O saldo resultante excede o limite de 16 dígitos inteiros e 3 casas decimais.");
        }
        estoque.setQuantidadeDisponivel(novoSaldo);
        try {
            estoqueRepository.saveAndFlush(estoque);
        } catch (DataIntegrityViolationException exception) {
            if (novoEstoque && conflitoUnicidadeEstoque(exception)) {
                // Não repetir operações em uma transação que pode estar marcada para rollback.
                throw new DatabaseException(
                        "Já existe estoque cadastrado para esta matéria-prima. Consulte o saldo e tente novamente.");
            }
            throw exception;
        }

        MovimentacaoMateriaPrima movimento = new MovimentacaoMateriaPrima();
        movimento.setOrigem("MANUAL");
        movimento.setProducao(null);
        movimento.setQuantidadeNecessariaSnapshot(null);
        movimento.setUnidadeMedidaSnapshot(null);
        movimento.setMateriaPrima(materiaPrima);
        movimento.setTipo(tipo);
        movimento.setQuantidade(quantidade);
        movimento.setObservacao(observacao);
        movimento.setDataMovimentacao(LocalDateTime.now());
        return mapper.toResponse(repository.saveAndFlush(movimento));
    }

    private MateriaPrima buscarMateriaPrima(Integer id) {
        return materiaPrimaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Matéria-prima não encontrada com o id: " + id));
    }

    private BigDecimal validarQuantidade(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new BusinessException("A quantidade deve ser maior que zero.");
        }
        if (quantidade.scale() > 3 || quantidade.precision() - quantidade.scale() > 16) {
            throw new BusinessException(
                    "A quantidade deve possuir no máximo 16 dígitos inteiros e 3 casas decimais.");
        }
        return quantidade.setScale(3);
    }

    private boolean conflitoUnicidadeEstoque(Throwable exception) {
        Throwable causa = exception;
        while (causa != null) {
            if (causa instanceof org.hibernate.exception.ConstraintViolationException constraint
                    && ESTOQUE_UNIQUE.equalsIgnoreCase(constraint.getConstraintName())) {
                return true;
            }
            String mensagem = causa.getMessage();
            if (mensagem != null && mensagem.toLowerCase(Locale.ROOT)
                    .contains(ESTOQUE_UNIQUE.toLowerCase(Locale.ROOT))) {
                return true;
            }
            Throwable proxima = causa.getCause();
            if (proxima == causa) {
                break;
            }
            causa = proxima;
        }
        return false;
    }
}
