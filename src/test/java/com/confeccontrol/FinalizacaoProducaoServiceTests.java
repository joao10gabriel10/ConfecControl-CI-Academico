package com.confeccontrol;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;
import com.confeccontrol.service.*;
import com.confeccontrol.mapper.*;
import com.confeccontrol.dto.request.FinalizacaoProducaoRequestDTO;
import com.confeccontrol.exception.*;

class FinalizacaoProducaoServiceTests {
    ProducaoRepository repo=mock(ProducaoRepository.class);
    ConsumoProducaoService consumo=mock(ConsumoProducaoService.class);
    EntradaProducaoService entrada=mock(EntradaProducaoService.class);
    ProducaoService service=new ProducaoService(repo,mock(ProdutoRepository.class),mock(ItemPedidoRepository.class),
            new ProducaoMapper(new ProdutoMapper()),consumo,entrada,mock(CongelamentoRoteiroService.class),mock(ProducaoServicoRepository.class));
    Producao p=new Producao();
    FinalizacaoProducaoRequestDTO dto=new FinalizacaoProducaoRequestDTO();
    @BeforeEach void setup(){
        var produto=new Produto();produto.setIdProduto(1);
        p.setIdProducao(1);p.setProduto(produto);p.setOrigem("ESTOQUE");p.setStatus("EM_ANDAMENTO");
        p.setQuantidadePlanejada(100);p.setQuantidadeProduzida(10);p.setDataInicio(LocalDate.of(2026,9,1));
        dto.setQuantidadeProduzida(80);dto.setDataFim(LocalDate.of(2026,9,17));
        when(repo.findByIdForUpdate(1)).thenReturn(Optional.of(p));
    }
    @ParameterizedTest @ValueSource(strings={"PEDIDO","ESTOQUE"})
    void finalizacaoParcial(String origem){
        p.setOrigem(origem);if(origem.equals("PEDIDO")){var item=new ItemPedido();item.setProduto(p.getProduto());p.setItemPedido(item);}
        var r=service.finalizar(1,dto);assertEquals("FINALIZADA",r.getStatus());assertEquals(80,r.getQuantidadeProduzida());assertEquals(dto.getDataFim(),r.getDataFim());
        var ordem=inOrder(repo,consumo,entrada);ordem.verify(repo).findByIdForUpdate(1);
        ordem.verify(entrada).validarNaoRegistrada(p);ordem.verify(consumo).validarConsumoRegistrado(p);
        ordem.verify(entrada).registrar(p,80,dto.getDataFim());ordem.verify(repo).flush();verify(consumo,never()).consumir(any());
    }
    @Test void quantidadeTotal(){dto.setQuantidadeProduzida(100);assertEquals(100,service.finalizar(1,dto).getQuantidadeProduzida());}
    @ParameterizedTest @NullSource @ValueSource(ints={0,-1,101})
    void quantidadeInvalida(Integer q){dto.setQuantidadeProduzida(q);rejeita();}
    @Test void dataNula(){dto.setDataFim(null);rejeita();}
    @Test void dataAnterior(){dto.setDataFim(p.getDataInicio().minusDays(1));rejeita();}
    @Test void dataFuturaPermitida(){dto.setDataFim(LocalDate.of(2099,1,1));assertEquals(dto.getDataFim(),service.finalizar(1,dto).getDataFim());}
    @ParameterizedTest @ValueSource(strings={"PLANEJADA","CANCELADA","Concluída"})
    void estadoInvalido(String s){p.setStatus(s);rejeita();}
    @Test void inexistente(){assertThrows(ResourceNotFoundException.class,()->service.finalizar(99,dto));}
    @Test void legado(){p.setProduto(null);rejeita();}
    @Test void legadoSemDataInicio(){p.setDataInicio(null);rejeita();}
    @Test void dataIgualAoInicioPermitida(){dto.setDataFim(p.getDataInicio());assertEquals(dto.getDataFim(),service.finalizar(1,dto).getDataFim());}
    @Test void semRastreabilidade(){doThrow(new BusinessException("legado")).when(consumo).validarConsumoRegistrado(p);rejeita();}
    @Test void andamentoComMovimento(){doThrow(new BusinessException("inconsistente")).when(entrada).validarNaoRegistrada(p);rejeita();}
    @Test void falhaEntradaPreservaProducao(){doThrow(new BusinessException("overflow")).when(entrada).registrar(p,80,dto.getDataFim());assertThrows(BusinessException.class,()->service.finalizar(1,dto));assertEquals("EM_ANDAMENTO",p.getStatus());assertEquals(10,p.getQuantidadeProduzida());assertNull(p.getDataFim());}
    void finalizada(){p.setStatus("FINALIZADA");p.setQuantidadeProduzida(80);p.setDataFim(dto.getDataFim());}
    @Test void repeticao(){finalizada();service.finalizar(1,dto);verify(entrada).validarRegistrada(p);verify(entrada,never()).registrar(any(),any(),any());verifyNoInteractions(consumo);verify(repo,never()).flush();}
    @Test void repeticaoQuantidadeDiferente(){finalizada();dto.setQuantidadeProduzida(79);rejeita();}
    @Test void repeticaoDataDiferente(){finalizada();dto.setDataFim(dto.getDataFim().plusDays(1));rejeita();}
    @Test void finalizadaSemMovimento(){finalizada();doThrow(new BusinessException("legado")).when(entrada).validarRegistrada(p);rejeita();}
    void rejeita(){assertThrows(BusinessException.class,()->service.finalizar(1,dto));verify(entrada,never()).registrar(any(),any(),any());verify(repo,never()).flush();}
}
