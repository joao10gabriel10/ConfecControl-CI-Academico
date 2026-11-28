package com.confeccontrol.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class ConsumoProducaoService {
    private static final String ORIGEM = "CONSUMO_PRODUCAO";
    private static final BigDecimal MAXIMO = new BigDecimal("9999999999999999.999");
    private static final Set<String> UNIDADES = Set.of("UNIDADE", "METRO", "QUILO", "LITRO");
    private final ProdutoRepository produtos;
    private final FichaTecnicaRepository fichas;
    private final FichaTecnicaItemRepository itens;
    private final MateriaPrimaRepository materias;
    private final EstoqueMateriaPrimaRepository estoques;
    private final MovimentacaoMateriaPrimaRepository movimentos;
    private final EntityManager entityManager;

    public ConsumoProducaoService(ProdutoRepository produtos, FichaTecnicaRepository fichas,
            FichaTecnicaItemRepository itens, MateriaPrimaRepository materias,
            EstoqueMateriaPrimaRepository estoques, MovimentacaoMateriaPrimaRepository movimentos,
            EntityManager entityManager) {
        this.produtos = produtos; this.fichas = fichas; this.itens = itens;
        this.materias = materias; this.estoques = estoques; this.movimentos = movimentos;
        this.entityManager = entityManager;
    }

    public void validarNaoConsumida(Producao producao) {
        if (producao.getFichaTecnica() != null || !movimentosDaProducao(producao).isEmpty()) {
            throw new BusinessException("Produção planejada possui rastreabilidade de consumo inconsistente.");
        }
    }

    public void validarConsumoRegistrado(Producao producao) {
        FichaTecnica ficha = producao.getFichaTecnica();
        if (ficha == null || producao.getProduto() == null || ficha.getProduto() == null
                || !Objects.equals(ficha.getProduto().getIdProduto(), producao.getProduto().getIdProduto())
                || producao.getQuantidadePlanejada() == null || producao.getQuantidadePlanejada() <= 0) {
            throw rastreabilidadeInvalida();
        }
        Map<Integer, BigDecimal> composicao = agrupar(itens.findByFichaTecnica_IdFichaTecnica(ficha.getIdFichaTecnica()));
        List<MovimentacaoMateriaPrima> registrados = movimentosDaProducao(producao);
        if (registrados.size() != composicao.size()) throw rastreabilidadeInvalida();
        Set<Integer> vistos = new HashSet<>();
        for (MovimentacaoMateriaPrima m : registrados) {
            Integer id = m.getMateriaPrima() == null ? null : m.getMateriaPrima().getIdMateriaPrima();
            BigDecimal unitario = composicao.get(id);
            if (unitario == null || !vistos.add(id) || !"SAIDA".equals(m.getTipo())
                    || m.getQuantidadeNecessariaSnapshot() == null
                    || unitario.compareTo(m.getQuantidadeNecessariaSnapshot()) != 0
                    || m.getQuantidade() == null
                    || total(unitario, producao.getQuantidadePlanejada()).compareTo(m.getQuantidade()) != 0
                    || m.getUnidadeMedidaSnapshot() == null || !UNIDADES.contains(m.getUnidadeMedidaSnapshot())) {
                throw rastreabilidadeInvalida();
            }
        }
    }

    public FichaTecnica consumir(Producao producao) {
        Integer produtoId = producao.getProduto().getIdProduto();
        produtos.findByIdForUpdate(produtoId).orElseThrow(() ->
                new ResourceNotFoundException("Produto não encontrado com o id: " + produtoId));
        List<FichaTecnica> ativas = fichas.findAllByProduto_IdProdutoAndAtivoTrue(produtoId);
        if (ativas.isEmpty()) throw new BusinessException("O produto não possui ficha técnica ativa.");
        if (ativas.size() != 1) throw new BusinessException(
                "O produto possui mais de uma ficha técnica ativa. Regularize o cadastro antes de iniciar a produção.");
        FichaTecnica ficha = ativas.get(0);
        Map<Integer, BigDecimal> unitarios = agrupar(itens.findByFichaTecnica_IdFichaTecnica(ficha.getIdFichaTecnica()));
        Map<Integer, MateriaPrima> bloqueadas = new LinkedHashMap<>();
        Map<Integer, BigDecimal> totais = new LinkedHashMap<>();
        Map<Integer, EstoqueMateriaPrima> saldos = new LinkedHashMap<>();

        for (Integer id : unitarios.keySet()) {
            MateriaPrima materia = materias.findByIdForRead(id).orElseThrow(() ->
                    new BusinessException("Matéria-prima da ficha técnica não encontrada: " + id));
            // O item EAGER pode ter carregado esta entidade antes de esperar pelo lock.
            entityManager.refresh(materia, LockModeType.PESSIMISTIC_READ);
            bloqueadas.put(id, materia);
        }
        for (var entry : bloqueadas.entrySet()) {
            MateriaPrima materia = entry.getValue();
            if (!Boolean.TRUE.equals(materia.getAtivo())) throw new BusinessException(
                    "A ficha técnica possui matéria-prima inativa: " + materia.getNome() + ".");
            if (materia.getUnidadeMedida() == null || !UNIDADES.contains(materia.getUnidadeMedida()))
                throw new BusinessException("Unidade de medida inválida na matéria-prima: " + materia.getNome());
            totais.put(entry.getKey(), total(unitarios.get(entry.getKey()), producao.getQuantidadePlanejada()));
        }
        for (Integer id : unitarios.keySet()) {
            EstoqueMateriaPrima estoque = estoques.findByMateriaPrimaIdForUpdate(id).orElseThrow(() ->
                    new BusinessException("Não há estoque disponível para a matéria-prima: " + bloqueadas.get(id).getNome()));
            saldos.put(id, estoque);
        }
        for (Integer id : unitarios.keySet()) {
            BigDecimal saldo = saldos.get(id).getQuantidadeDisponivel();
            if (saldo == null || saldo.compareTo(totais.get(id)) < 0) throw new BusinessException(
                    "Estoque insuficiente para a matéria-prima: " + bloqueadas.get(id).getNome());
        }
        for (Integer id : unitarios.keySet()) {
            EstoqueMateriaPrima estoque = saldos.get(id);
            estoque.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel().subtract(totais.get(id)));
        }
        LocalDateTime agora = LocalDateTime.now();
        for (Integer id : unitarios.keySet()) {
            MovimentacaoMateriaPrima movimento = new MovimentacaoMateriaPrima();
            movimento.setProducao(producao);
            movimento.setMateriaPrima(bloqueadas.get(id));
            movimento.setTipo("SAIDA");
            movimento.setOrigem(ORIGEM);
            movimento.setQuantidade(totais.get(id));
            movimento.setQuantidadeNecessariaSnapshot(unitarios.get(id));
            movimento.setUnidadeMedidaSnapshot(bloqueadas.get(id).getUnidadeMedida());
            movimento.setDataMovimentacao(agora);
            movimentos.save(movimento);
        }
        return ficha;
    }

    private List<MovimentacaoMateriaPrima> movimentosDaProducao(Producao producao) {
        return movimentos.findByProducao_IdProducaoAndOrigem(producao.getIdProducao(), ORIGEM);
    }

    private Map<Integer, BigDecimal> agrupar(List<FichaTecnicaItem> composicao) {
        if (composicao.isEmpty()) throw new BusinessException("A ficha técnica ativa do produto não possui itens.");
        Map<Integer, BigDecimal> resultado = new TreeMap<>();
        for (FichaTecnicaItem item : composicao) {
            if (item.getMateriaPrima() == null || item.getMateriaPrima().getIdMateriaPrima() == null)
                throw new BusinessException("Ficha técnica possui item sem matéria-prima.");
            resultado.merge(item.getMateriaPrima().getIdMateriaPrima(),
                    decimal(item.getQuantidadeNecessaria()), BigDecimal::add);
        }
        resultado.replaceAll((id, quantidade) -> decimal(quantidade));
        return resultado;
    }

    private BigDecimal total(BigDecimal unitario, Integer planejada) {
        return decimal(unitario.multiply(BigDecimal.valueOf(planejada)));
    }

    private BigDecimal decimal(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0 || quantidade.compareTo(MAXIMO) > 0)
            throw new BusinessException("O consumo deve ser positivo e respeitar o limite de DECIMAL(19,3).");
        try {
            return quantidade.setScale(3, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new BusinessException("O consumo deve possuir no máximo 3 casas decimais, sem arredondamento.");
        }
    }

    private BusinessException rastreabilidadeInvalida() {
        return new BusinessException("Produção em andamento sem registro de consumo consistente. Não é permitido consumir retroativamente.");
    }
}
