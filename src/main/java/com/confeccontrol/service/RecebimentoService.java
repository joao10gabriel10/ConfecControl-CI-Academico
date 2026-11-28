package com.confeccontrol.service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.RecebimentoRequestDTO;
import com.confeccontrol.dto.response.RecebimentoResponseDTO;
import com.confeccontrol.exception.BusinessException;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.model.RecebimentoConta;
import com.confeccontrol.repository.ContaReceberRepository;
import com.confeccontrol.repository.PedidoRepository;
import com.confeccontrol.repository.RecebimentoContaRepository;
import com.confeccontrol.security.UsuarioPrincipal;

@Service
public class RecebimentoService {
    private final ContaReceberRepository contas;
    private final PedidoRepository pedidos;
    private final RecebimentoContaRepository recebimentos;
    public RecebimentoService(ContaReceberRepository c, PedidoRepository p, RecebimentoContaRepository r) { contas=c; pedidos=p; recebimentos=r; }
    @Transactional(readOnly=true)
    public List<RecebimentoResponseDTO> listarTodos() { return recebimentos.findAll().stream().map(RecebimentoResponseDTO::from).toList(); }
    @Transactional(readOnly=true)
    public List<RecebimentoResponseDTO> listar(Integer id) {
        if (!contas.existsById(id)) throw new ResourceNotFoundException("Conta a receber não encontrada.");
        return recebimentos.findByConta_IdContaReceber(id).map(r -> List.of(RecebimentoResponseDTO.from(r))).orElseGet(List::of);
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public RecebimentoResponseDTO registrar(Integer id, RecebimentoRequestDTO dto, String chave, UsuarioPrincipal usuario) {
        if (chave == null || !chave.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) throw new BusinessException("Informe Idempotency-Key no formato UUID.");
        chave=chave.toLowerCase(Locale.ROOT);
        BigDecimal valor;
        try { valor=dto.valor().setScale(2,RoundingMode.UNNECESSARY); } catch (ArithmeticException e) { throw new BusinessException("Informe valor com até duas casas decimais."); }
        if (valor.signum() <= 0 || valor.precision()>19 || !Set.of("PIX","DINHEIRO","CARTAO_CREDITO","CARTAO_DEBITO").contains(dto.formaRecebida())) throw new BusinessException("Valor ou forma de recebimento inválidos.");
        Integer pedidoId=contas.findPedidoId(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        pedidos.findByIdForUpdate(pedidoId).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado."));
        var conta=contas.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Conta a receber não encontrada."));
        if (conta.getPedido()==null || !Objects.equals(conta.getPedido().getIdPedido(),pedidoId)) throw new BusinessException("A conta mudou. Atualize os dados.");
        var anterior=recebimentos.findByChave(chave);
        if (anterior.isPresent()) {
            var r=anterior.get();
            if (!Objects.equals(r.getIdUsuario(),usuario.idUsuario()) || !Objects.equals(r.getConta().getIdContaReceber(),id) || r.getValor().compareTo(valor)!=0 || !r.getDataRecebimento().equals(dto.dataRecebimento()) || !r.getFormaRecebida().equals(dto.formaRecebida())) throw new DatabaseException("Chave já utilizada com dados diferentes.");
            return RecebimentoResponseDTO.from(r);
        }
        if (recebimentos.findByConta_IdContaReceber(id).isPresent()) throw new DatabaseException("Conta já possui recebimento registrado.");
        if (!"PENDENTE".equals(PedidoRegras.status(conta.getStatus()))) throw new BusinessException("Somente conta pendente pode receber pagamento.");
        if (conta.getValor()==null || !Double.isFinite(conta.getValor())) throw new BusinessException("Valor da conta inválido.");
        BigDecimal devido;
        try { devido=BigDecimal.valueOf(conta.getValor()).setScale(2,RoundingMode.UNNECESSARY); } catch (ArithmeticException e) { throw new BusinessException("Valor da conta não pode ser representado em centavos."); }
        if (devido.signum()<=0 || devido.compareTo(valor)!=0) throw new BusinessException("O valor recebido deve corresponder integralmente ao valor da conta.");
        var salvo=recebimentos.saveAndFlush(new RecebimentoConta(conta,valor,dto.dataRecebimento(),dto.formaRecebida(),usuario.idUsuario(),chave));
        conta.setStatus("PAGA"); contas.save(conta);
        return RecebimentoResponseDTO.from(salvo);
    }
}
