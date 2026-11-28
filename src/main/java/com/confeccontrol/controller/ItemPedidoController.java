package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.ItemPedidoRequestDTO;
import com.confeccontrol.dto.response.ItemPedidoResponseDTO;
import com.confeccontrol.service.ItemPedidoService;
import com.confeccontrol.service.PedidoCriacaoService;
import com.confeccontrol.security.UsuarioPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/itens-pedido")
public class ItemPedidoController {

    private final ItemPedidoService itemPedidoService;
    private final PedidoCriacaoService criacaoService;

    public ItemPedidoController(ItemPedidoService itemPedidoService, PedidoCriacaoService criacaoService) {
        this.itemPedidoService = itemPedidoService;
        this.criacaoService = criacaoService;
    }

    @GetMapping
    public List<ItemPedidoResponseDTO> listar() {
        return itemPedidoService.listar();
    }

    @GetMapping("/{id}")
    public ItemPedidoResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return itemPedidoService.buscarPorId(id);
    }

    @GetMapping("/pedido/{id}")
    public List<ItemPedidoResponseDTO> listarPorPedido(
            @PathVariable Integer id) {

        return itemPedidoService.listarPorPedido(id);
    }

    @PostMapping
    public ResponseEntity<ItemPedidoResponseDTO> salvar(
            @Valid @RequestBody ItemPedidoRequestDTO dto,
            @RequestHeader(value = "Idempotency-Key", required = false) String chave,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {

        ItemPedidoResponseDTO itemSalvo = criacaoService.criarItem(dto, chave, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(itemSalvo);
    }

    @PutMapping("/{id}")
    public ItemPedidoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ItemPedidoRequestDTO dto) {

        return itemPedidoService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id) {

        itemPedidoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
