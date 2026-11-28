package com.confeccontrol.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.*;
import com.confeccontrol.dto.response.PedidoResponseDTO;
import com.confeccontrol.dto.response.ItemPedidoResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.PedidoMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;
import com.confeccontrol.security.UsuarioPrincipal;
import org.springframework.security.access.AccessDeniedException;
import tools.jackson.databind.ObjectMapper;

@Service
public class PedidoCriacaoService {
    private final PedidoService pedidos;
    private final PedidoRepository repository;
    private final ItemPedidoRepository itens;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;
    private final UsuarioRepository usuarios;
    private final PedidoCriacaoRepository criacoes;
    private final PedidoMapper mapper;
    private final ObjectMapper json;
    private final ItemPedidoService itemService;
    public PedidoCriacaoService(PedidoService pedidos, PedidoRepository repository, ItemPedidoRepository itens,
            ClienteRepository clientes, ProdutoRepository produtos, UsuarioRepository usuarios,
            PedidoCriacaoRepository criacoes, PedidoMapper mapper, ObjectMapper json, ItemPedidoService itemService) {
        this.pedidos=pedidos; this.repository=repository; this.itens=itens; this.clientes=clientes;
        this.produtos=produtos; this.usuarios=usuarios; this.criacoes=criacoes; this.mapper=mapper; this.json=json;
        this.itemService=itemService;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PedidoResponseDTO criar(PedidoRequestDTO dto, String chave, UsuarioPrincipal principal) {
        chave = validarChave(chave);
        PedidoRegras.dinheiro(dto.getValorTotal());
        return executar(chave, principal, hash(dto), PedidoResponseDTO.class, () -> {
            PedidoRegras.validarCriacao(dto.getStatus());
            PedidoRegras.validarFormaPagamento(dto.getFormaPagamento());
            return dto instanceof PedidoCompletoRequestDTO completo ? criarCompleto(completo) : pedidos.salvar(dto);
        });
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ItemPedidoResponseDTO criarItem(ItemPedidoRequestDTO dto, String chave, UsuarioPrincipal principal) {
        chave = validarChave(chave);
        PedidoRegras.validarQuantidade(dto.getQuantidade());
        String hash = hashTexto(json.writeValueAsString(Arrays.asList("item-v1", dto.getIdPedido(), dto.getIdProduto(),
            dto.getQuantidade(), PedidoRegras.dinheiro(dto.getPrecoUnitario()).stripTrailingZeros().toPlainString())));
        return executar(chave, principal, hash, ItemPedidoResponseDTO.class, () -> itemService.salvar(dto));
    }

    private <T> T executar(String chave, UsuarioPrincipal principal, String hash, Class<T> resposta,
            java.util.function.Supplier<T> criacao) {
        Long usuario = principal.idUsuario();
        // Lock de linha, compartilhado entre instâncias: serializa chaves concorrentes do mesmo usuário.
        Usuario atual = usuarios.lockById(usuario).orElseThrow(() -> new AccessDeniedException("Sessão inválida."));
        if (!principal.corresponde(atual) || atual.getTipo() != TipoUsuario.ADMINISTRADOR)
            throw new AccessDeniedException("A autorização da sessão mudou enquanto a criação aguardava processamento.");
        var anterior = criacoes.findByIdUsuarioAndChave(usuario, chave);
        if (anterior.isPresent()) {
            if (!anterior.get().getHashRequisicao().equals(hash)) throw new DatabaseException("Idempotency-Key já utilizada com conteúdo diferente.");
            return json.readValue(anterior.get().getResposta(), resposta);
        }
        T resultado = criacao.get();
        criacoes.saveAndFlush(new PedidoCriacao(usuario, chave, hash, json.writeValueAsString(resultado)));
        return resultado;
    }

    private PedidoResponseDTO criarCompleto(PedidoCompletoRequestDTO dto) {
        if (dto.getItens() == null || dto.getItens().isEmpty()) throw new BusinessException("Inclua pelo menos um item.");
        Cliente cliente = clientes.findById(dto.getIdCliente()).orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));
        dto.setStatus(PedidoRegras.status(dto.getStatus()));
        Pedido pedido = mapper.toEntity(dto, cliente);
        List<ItemPedido> linhas = new ArrayList<>();
        // Valida toda a composição antes do primeiro INSERT. Qualquer falha posterior também faz rollback integral.
        for (var input : dto.getItens()) {
            if (input == null) throw new BusinessException("Item não pode ser nulo.");
            PedidoRegras.validarQuantidade(input.getQuantidade());
            Produto produto = produtos.findById(input.getIdProduto()).orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado: " + input.getIdProduto()));
            ItemPedido item = new ItemPedido(); item.setPedido(pedido); item.setProduto(produto);
            item.setQuantidade(input.getQuantidade()); item.setPrecoUnitario(PedidoRegras.dinheiro(input.getPrecoUnitario())); linhas.add(item);
        }
        BigDecimal total = PedidoRegras.total(linhas);
        PedidoRegras.conferirTotal(dto.getValorTotal(), total);
        if (!Double.isFinite(total.doubleValue()) || BigDecimal.valueOf(total.doubleValue()).compareTo(total) != 0)
            throw new BusinessException("Total fora da representação monetária suportada.");
        pedido.setValorTotal(total.doubleValue());
        repository.saveAndFlush(pedido);
        itens.saveAllAndFlush(linhas);
        return mapper.toResponse(pedido);
    }

    private String validarChave(String chave) {
        if (chave == null || !chave.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"))
            throw new BusinessException("Informe Idempotency-Key no formato UUID. Reutilize a mesma chave para repetir a mesma criação.");
        return chave.toLowerCase(Locale.ROOT);
    }
    private String hash(PedidoRequestDTO dto) {
        var canonical = new ArrayList<Object>();
        canonical.add(dto instanceof PedidoCompletoRequestDTO ? "completo-v1" : "cabecalho-v1");
        canonical.add(dto.getIdCliente()); canonical.add(dto.getDataPedido()); canonical.add(PedidoRegras.status(dto.getStatus()));
        canonical.add(dto.getFormaPagamento()); canonical.add(dto.getParcelas());
        if (dto.getCondicaoPagamento() != null || dto.getVencimentoAcordado() != null) {
            canonical.add(dto.getCondicaoPagamento()); canonical.add(dto.getVencimentoAcordado());
        }
        canonical.add(dto.getValorTotal() == null ? null : BigDecimal.valueOf(dto.getValorTotal()).stripTrailingZeros().toPlainString());
        if (dto instanceof PedidoCompletoRequestDTO completo) canonical.add(completo.getItens() == null ? null : completo.getItens().stream()
            .map(i -> i == null ? null : Arrays.asList(i.getIdProduto(), i.getQuantidade(), i.getPrecoUnitario() == null ? null : i.getPrecoUnitario().stripTrailingZeros().toPlainString())).toList());
        return hashTexto(json.writeValueAsString(canonical));
    }
    private String hashTexto(String canonical) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
