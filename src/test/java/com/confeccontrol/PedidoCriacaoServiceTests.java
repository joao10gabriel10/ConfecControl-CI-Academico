package com.confeccontrol;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.access.AccessDeniedException;
import com.confeccontrol.dto.request.PedidoRequestDTO;
import com.confeccontrol.mapper.PedidoMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;
import com.confeccontrol.security.UsuarioPrincipal;
import com.confeccontrol.service.*;
import tools.jackson.databind.ObjectMapper;

class PedidoCriacaoServiceTests {
    @ParameterizedTest @ValueSource(strings={"INATIVO","PERFIL","CREDENCIAL","VERSAO"})
    void autorizacaoEhRevalidadaDepoisDeAguardarLock(String alteracao) {
        var usuarios=mock(UsuarioRepository.class); var criacoes=mock(PedidoCriacaoRepository.class);
        var pedidos=mock(PedidoService.class); var repo=mock(PedidoRepository.class); var itens=mock(ItemPedidoRepository.class);
        var clientes=mock(ClienteRepository.class); var produtos=mock(ProdutoRepository.class);
        var service=new PedidoCriacaoService(pedidos,repo,itens,clientes,produtos,usuarios,criacoes,new PedidoMapper(),new ObjectMapper(),mock(ItemPedidoService.class));
        var user=new Usuario(1L,"Admin","admin","fixture-hash",TipoUsuario.ADMINISTRADOR);var principal=UsuarioPrincipal.from(user);
        switch(alteracao) {case "INATIVO" -> user.setAtivo(false); case "PERFIL" -> user.setTipo(TipoUsuario.ENCARREGADO);
            case "CREDENCIAL" -> user.setSenha("hash-alterado"); case "VERSAO" -> user.incrementarVersaoSeguranca();}
        when(usuarios.lockById(1L)).thenReturn(Optional.of(user));var dto=new PedidoRequestDTO();dto.setValorTotal(1.0);
        assertThrows(AccessDeniedException.class,()->service.criar(dto,UUID.randomUUID().toString(),principal));
        verifyNoInteractions(criacoes,pedidos,repo,itens,clientes,produtos);
    }
}
