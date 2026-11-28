package com.confeccontrol.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeSet;
import java.util.Objects;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.confeccontrol.dto.request.FichaTecnicaItemRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaItemResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.FichaTecnicaItemMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
public class FichaTecnicaItemService {

    private final FichaTecnicaItemRepository repository;
    private final FichaTecnicaRepository fichaRepository;
    private final MateriaPrimaRepository materiaPrimaRepository;
    private final FichaTecnicaItemMapper mapper;
    private final ProdutoRepository produtos;
    private final ProducaoRepository producoes;
    private final EntityManager entityManager;

    public FichaTecnicaItemService(FichaTecnicaItemRepository repository,
            FichaTecnicaRepository fichaRepository, MateriaPrimaRepository materiaPrimaRepository,
            FichaTecnicaItemMapper mapper, ProdutoRepository produtos,
            ProducaoRepository producoes, EntityManager entityManager) {
        this.repository = repository;
        this.fichaRepository = fichaRepository;
        this.materiaPrimaRepository = materiaPrimaRepository;
        this.mapper = mapper;
        this.produtos = produtos;
        this.producoes = producoes;
        this.entityManager = entityManager;
    }

    public List<FichaTecnicaItemResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public FichaTecnicaItemResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    public List<FichaTecnicaItemResponseDTO> listarPorFicha(Integer idFichaTecnica) {
        buscarFicha(idFichaTecnica);
        return repository.findByFichaTecnica_IdFichaTecnica(idFichaTecnica)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FichaTecnicaItemResponseDTO salvar(FichaTecnicaItemRequestDTO dto) {
        FichaTecnica ficha = buscarFicha(dto.getIdFichaTecnica());
        bloquearComposicao(ficha);
        MateriaPrima materiaPrima = buscarMateriaPrima(dto.getIdMateriaPrima());
        validarDuplicidade(dto, null);
        return mapper.toResponse(repository.save(mapper.toEntity(dto, ficha, materiaPrima)));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FichaTecnicaItemResponseDTO atualizar(Integer id, FichaTecnicaItemRequestDTO dto) {
        FichaTecnicaItem entity = buscarEntidadePorId(id);
        FichaTecnica ficha = buscarFicha(dto.getIdFichaTecnica());
        Integer fichaAnterior = entity.getFichaTecnica().getIdFichaTecnica();
        bloquearComposicao(entity.getFichaTecnica(), ficha);
        entityManager.refresh(entity);
        validarFichaAnterior(entity, fichaAnterior);
        MateriaPrima materiaPrima = buscarMateriaPrima(dto.getIdMateriaPrima());
        validarDuplicidade(dto, id);
        mapper.updateEntity(entity, dto, ficha, materiaPrima);
        return mapper.toResponse(repository.save(entity));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        FichaTecnicaItem entity = buscarEntidadePorId(id);
        Integer fichaAnterior = entity.getFichaTecnica().getIdFichaTecnica();
        bloquearComposicao(entity.getFichaTecnica());
        entityManager.refresh(entity);
        validarFichaAnterior(entity, fichaAnterior);
        try {
            repository.delete(entity);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não é possível excluir o item da ficha técnica, pois existem registros vinculados.");
        }
    }

    private void bloquearComposicao(FichaTecnica... fichas) {
        Map<Integer, Integer> produtosAnteriores = new HashMap<>();
        for (FichaTecnica ficha : fichas)
            produtosAnteriores.put(ficha.getIdFichaTecnica(), ficha.getProduto().getIdProduto());
        for (Integer id : new TreeSet<>(produtosAnteriores.values())) {
            produtos.findByIdForUpdate(id).orElseThrow(() ->
                    new ResourceNotFoundException("Produto não encontrado com o id: " + id));
        }
        for (FichaTecnica ficha : fichas) {
            entityManager.refresh(ficha);
            if (!Objects.equals(produtosAnteriores.get(ficha.getIdFichaTecnica()), ficha.getProduto().getIdProduto())) {
                throw new BusinessException("A ficha técnica foi alterada concorrentemente. Consulte e tente novamente.");
            }
            if (producoes.existsByFichaTecnica_IdFichaTecnica(ficha.getIdFichaTecnica())) {
                throw new BusinessException("A composição de uma ficha técnica utilizada em produção não pode ser alterada.");
            }
        }
    }

    private void validarFichaAnterior(FichaTecnicaItem item, Integer idFicha) {
        if (!Objects.equals(idFicha, item.getFichaTecnica().getIdFichaTecnica())) {
            throw new BusinessException("O item foi alterado concorrentemente. Consulte e tente novamente.");
        }
    }

    private FichaTecnicaItem buscarEntidadePorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Item da ficha técnica não encontrado com o id: " + id));
    }

    private FichaTecnica buscarFicha(Integer id) {
        return fichaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Ficha técnica não encontrada com o id: " + id));
    }

    private MateriaPrima buscarMateriaPrima(Integer id) {
        return materiaPrimaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Matéria-prima não encontrada com o id: " + id));
    }

    private void validarDuplicidade(FichaTecnicaItemRequestDTO dto, Integer id) {
        boolean duplicado = id == null
                ? repository.existsByFichaTecnica_IdFichaTecnicaAndMateriaPrima_IdMateriaPrima(
                        dto.getIdFichaTecnica(), dto.getIdMateriaPrima())
                : repository.existsByFichaTecnica_IdFichaTecnicaAndMateriaPrima_IdMateriaPrimaAndIdFichaTecnicaItemNot(
                        dto.getIdFichaTecnica(), dto.getIdMateriaPrima(), id);
        if (duplicado) {
            throw new BusinessException("Esta matéria-prima já está cadastrada na ficha técnica.");
        }
    }
}
