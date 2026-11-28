package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.PedidoRequestDTO;
import com.confeccontrol.dto.response.PedidoResponseDTO;
import com.confeccontrol.service.PedidoService;
import com.confeccontrol.service.PedidoCriacaoService;
import com.confeccontrol.dto.request.PedidoCompletoRequestDTO;
import com.confeccontrol.security.UsuarioPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoCriacaoService criacaoService;

    public PedidoController(PedidoService pedidoService, PedidoCriacaoService criacaoService) {
        this.pedidoService = pedidoService;
        this.criacaoService = criacaoService;
    }

    @GetMapping
    public List<PedidoResponseDTO> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return pedidoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> salvar(
            @Valid @RequestBody PedidoRequestDTO dto,
            @RequestHeader(value = "Idempotency-Key", required = false) String chave,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        PedidoResponseDTO pedidoSalvo = criacaoService.criar(dto, chave, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pedidoSalvo);
    }

    @PostMapping("/com-itens")
    public ResponseEntity<PedidoResponseDTO> salvarCompleto(@Valid @RequestBody PedidoCompletoRequestDTO dto,
            @RequestHeader(value = "Idempotency-Key", required = false) String chave,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(criacaoService.criar(dto, chave, usuario));
    }

    @PutMapping("/{id}")
    public PedidoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoRequestDTO dto) {

        return pedidoService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id) {

        pedidoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
