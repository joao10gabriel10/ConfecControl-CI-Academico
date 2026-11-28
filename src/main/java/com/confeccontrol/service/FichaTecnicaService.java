package com.confeccontrol.service;

import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.confeccontrol.dto.request.FichaTecnicaRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.FichaTecnicaMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
public class FichaTecnicaService {

    private final FichaTecnicaRepository repository;
    private final ProdutoRepository produtoRepository;
    private final FichaTecnicaMapper mapper;
    private final ProducaoRepository producoes;
    private final EntityManager entityManager;

    public FichaTecnicaService(FichaTecnicaRepository repository,
            ProdutoRepository produtoRepository, FichaTecnicaMapper mapper,
            ProducaoRepository producoes, EntityManager entityManager) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
        this.mapper = mapper;
        this.producoes = producoes;
        this.entityManager = entityManager;
    }

    public List<FichaTecnicaResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public FichaTecnicaResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    public List<FichaTecnicaResponseDTO> listarPorProduto(Integer idProduto) {
        buscarProduto(idProduto);
        return repository.findByProduto_IdProduto(idProduto).stream().map(mapper::toResponse).toList();
    }

    public FichaTecnicaResponseDTO buscarAtivaPorProduto(Integer idProduto) {
        buscarProduto(idProduto);
        return mapper.toResponse(repository.findByProduto_IdProdutoAndAtivoTrue(idProduto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ficha técnica ativa não encontrada para o produto com o id: " + idProduto)));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FichaTecnicaResponseDTO salvar(FichaTecnicaRequestDTO dto) {
        bloquearProdutos(dto.getIdProduto());
        Produto produto = buscarProduto(dto.getIdProduto());
        validarDuplicidade(dto, null);
        return mapper.toResponse(repository.save(mapper.toEntity(dto, produto)));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FichaTecnicaResponseDTO atualizar(Integer id, FichaTecnicaRequestDTO dto) {
        FichaTecnica entity = buscarEntidadePorId(id);
        Integer produtoAnterior = entity.getProduto().getIdProduto();
        bloquearProdutos(produtoAnterior, dto.getIdProduto());
        atualizarLeitura(entity, produtoAnterior);
        if (producoes.existsByFichaTecnica_IdFichaTecnica(id)
                && (!Objects.equals(produtoAnterior, dto.getIdProduto())
                    || !Objects.equals(entity.getVersao(), dto.getVersao())
                    || !Objects.equals(entity.getDataCriacao(), dto.getDataCriacao()))) {
            throw new BusinessException("Ficha técnica utilizada em produção permite alterar somente ativo.");
        }
        Produto produto = buscarProduto(dto.getIdProduto());
        validarDuplicidade(dto, id);
        mapper.updateEntity(entity, dto, produto);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        FichaTecnica entity = buscarEntidadePorId(id);
        Integer produtoAnterior = entity.getProduto().getIdProduto();
        bloquearProdutos(produtoAnterior);
        atualizarLeitura(entity, produtoAnterior);
        if (producoes.existsByFichaTecnica_IdFichaTecnica(id)) {
            throw new BusinessException("Ficha técnica utilizada em produção não pode ser excluída.");
        }
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir a ficha técnica, pois existem registros vinculados.");
        }
    }

    private void bloquearProdutos(Integer... ids) {
        for (Integer id : new TreeSet<>(List.of(ids))) {
            produtoRepository.findByIdForUpdate(id).orElseThrow(() ->
                    new ResourceNotFoundException("Produto não encontrado com o id: " + id));
        }
    }

    private void atualizarLeitura(FichaTecnica ficha, Integer produtoEsperado) {
        entityManager.refresh(ficha);
        if (!Objects.equals(produtoEsperado, ficha.getProduto().getIdProduto())) {
            throw new BusinessException("A ficha técnica foi alterada concorrentemente. Consulte e tente novamente.");
        }
    }

    private FichaTecnica buscarEntidadePorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Ficha técnica não encontrada com o id: " + id));
    }

    private Produto buscarProduto(Integer id) {
        return produtoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Produto não encontrado com o id: " + id));
    }

    private void validarDuplicidade(FichaTecnicaRequestDTO dto, Integer id) {
        boolean versaoDuplicada = id == null
                ? repository.existsByProduto_IdProdutoAndVersao(dto.getIdProduto(), dto.getVersao())
                : repository.existsByProduto_IdProdutoAndVersaoAndIdFichaTecnicaNot(
                        dto.getIdProduto(), dto.getVersao(), id);
        if (versaoDuplicada) {
            throw new BusinessException("Já existe uma ficha técnica com esta versão para o produto.");
        }
        if (Boolean.TRUE.equals(dto.getAtivo())) {
            boolean outraAtiva = id == null
                    ? repository.existsByProduto_IdProdutoAndAtivoTrue(dto.getIdProduto())
                    : repository.existsByProduto_IdProdutoAndAtivoTrueAndIdFichaTecnicaNot(dto.getIdProduto(), id);
            if (outraAtiva) {
                throw new BusinessException("Já existe uma ficha técnica ativa para este produto.");
            }
        }
    }
}
