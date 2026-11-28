package com.confeccontrol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.confeccontrol.dto.request.AjusteEstoqueRequestDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.mapper.AjusteEstoqueMapper;
import com.confeccontrol.model.AjusteEstoque;
import com.confeccontrol.model.EstoqueProduto;
import com.confeccontrol.model.Produto;
import com.confeccontrol.repository.AjusteEstoqueRepository;
import com.confeccontrol.repository.EstoqueProdutoRepository;
import com.confeccontrol.repository.ProdutoRepository;
import com.confeccontrol.service.AjusteEstoqueService;

@ExtendWith(MockitoExtension.class)
class AjusteEstoqueServiceTests {

    @Mock private AjusteEstoqueRepository ajusteRepository;
    @Mock private EstoqueProdutoRepository estoqueRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private AjusteEstoqueMapper ajusteMapper;

    private AjusteEstoqueService service;
    private Produto produto;
    private AjusteEstoque ajuste;

    @BeforeEach
    void configurar() {
        service = new AjusteEstoqueService(
                ajusteRepository,
                estoqueRepository,
                produtoRepository,
                ajusteMapper);

        produto = new Produto();
        produto.setIdProduto(1);
        ajuste = new AjusteEstoque();

        when(produtoRepository.findByIdForUpdate(1)).thenReturn(Optional.of(produto));
    }

    @Test
    void entradaComEstoqueExistenteDeveUsarBuscaBloqueanteESomarSaldo() {
        AjusteEstoqueRequestDTO dto = criarDto("ENTRADA", 5);
        EstoqueProduto estoque = criarEstoque(10);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.of(estoque));
        when(ajusteRepository.save(ajuste)).thenReturn(ajuste);

        service.salvar(dto);

        assertEquals(15, estoque.getQuantidadeDisponivel());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(estoqueRepository, never()).findByProduto_IdProduto(any());
        verify(estoqueRepository).save(estoque);
        verify(ajusteRepository).save(ajuste);
        var ordem = org.mockito.Mockito.inOrder(produtoRepository, estoqueRepository);
        ordem.verify(produtoRepository).findByIdForUpdate(1);
        ordem.verify(estoqueRepository).findByProdutoIdForUpdate(1);
    }

    @Test
    void saidaComEstoqueSuficienteDeveUsarBuscaBloqueanteESubtrairSaldo() {
        AjusteEstoqueRequestDTO dto = criarDto("SAIDA", 4);
        EstoqueProduto estoque = criarEstoque(10);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.of(estoque));
        when(ajusteRepository.save(ajuste)).thenReturn(ajuste);

        service.salvar(dto);

        assertEquals(6, estoque.getQuantidadeDisponivel());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(estoqueRepository, never()).findByProduto_IdProduto(any());
        verify(estoqueRepository).save(estoque);
        verify(ajusteRepository).save(ajuste);
    }

    @Test
    void saidaComSaldoInsuficienteNaoDeveSalvarEstoqueNemAjuste() {
        AjusteEstoqueRequestDTO dto = criarDto("SAIDA", 11);
        EstoqueProduto estoque = criarEstoque(10);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.of(estoque));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.salvar(dto));

        assertEquals("Estoque insuficiente.", exception.getMessage());
        assertEquals(10, estoque.getQuantidadeDisponivel());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(estoqueRepository, never()).save(any());
        verify(ajusteRepository, never()).save(any());
    }

    @Test
    void saidaSemEstoqueNaoDeveCriarEstoqueNemSalvarAjuste() {
        AjusteEstoqueRequestDTO dto = criarDto("SAIDA", 2);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.salvar(dto));

        assertEquals(
                "Não existe estoque para realizar saída.",
                exception.getMessage());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(estoqueRepository, never()).save(any());
        verify(ajusteRepository, never()).save(any());
    }

    @Test
    void entradaSemEstoqueDeveCriarEstoquePartindoDeZero() {
        AjusteEstoqueRequestDTO dto = criarDto("ENTRADA", 7);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.empty());
        when(ajusteRepository.save(ajuste)).thenReturn(ajuste);

        service.salvar(dto);

        ArgumentCaptor<EstoqueProduto> captor =
                ArgumentCaptor.forClass(EstoqueProduto.class);
        verify(estoqueRepository).save(captor.capture());
        EstoqueProduto estoqueCriado = captor.getValue();
        assertSame(produto, estoqueCriado.getProduto());
        assertEquals(7, estoqueCriado.getQuantidadeDisponivel());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(ajusteRepository).save(ajuste);
    }

    @Test
    void tipoInvalidoNaoDeveAlterarSaldoNemSalvar() {
        AjusteEstoqueRequestDTO dto = criarDto("TRANSFERENCIA", 3);
        EstoqueProduto estoque = criarEstoque(10);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.of(estoque));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.salvar(dto));

        assertEquals(
                "Tipo de movimentação inválido. Use ENTRADA ou SAIDA.",
                exception.getMessage());
        assertEquals(10, estoque.getQuantidadeDisponivel());
        verify(estoqueRepository).findByProdutoIdForUpdate(1);
        verify(estoqueRepository, never()).save(any());
        verify(ajusteRepository, never()).save(any());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.NullSource
    @org.junit.jupiter.params.provider.ValueSource(ints = {-1, Integer.MAX_VALUE})
    void saldoInvalidoOuOverflowNaoSalva(Integer saldo) {
        var dto = criarDto("ENTRADA", 1);
        var estoque = new EstoqueProduto(); estoque.setProduto(produto); estoque.setQuantidadeDisponivel(saldo);
        prepararMapeamento(dto);
        when(estoqueRepository.findByProdutoIdForUpdate(1)).thenReturn(Optional.of(estoque));
        assertThrows(BusinessException.class, () -> service.salvar(dto));
        assertEquals(saldo, estoque.getQuantidadeDisponivel());
        verify(estoqueRepository, never()).save(any()); verify(ajusteRepository, never()).save(any());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.NullSource
    @org.junit.jupiter.params.provider.ValueSource(ints = {0, -1})
    void quantidadeInvalidaNaoConsultaEstoque(Integer quantidade) {
        var dto = criarDto("ENTRADA", 1); dto.setQuantidade(quantidade);
        assertThrows(BusinessException.class, () -> service.salvar(dto));
        org.mockito.Mockito.verifyNoInteractions(estoqueRepository, ajusteRepository, ajusteMapper);
    }

    private AjusteEstoqueRequestDTO criarDto(String tipo, int quantidade) {
        AjusteEstoqueRequestDTO dto = new AjusteEstoqueRequestDTO();
        dto.setIdProduto(1);
        dto.setTipoMovimentacao(tipo);
        dto.setQuantidade(quantidade);
        return dto;
    }

    private EstoqueProduto criarEstoque(int quantidade) {
        EstoqueProduto estoque = new EstoqueProduto();
        estoque.setProduto(produto);
        estoque.setQuantidadeDisponivel(quantidade);
        return estoque;
    }

    private void prepararMapeamento(AjusteEstoqueRequestDTO dto) {
        when(ajusteMapper.toEntity(dto, produto)).thenReturn(ajuste);
    }
}
