package com.confeccontrol.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.response.EstoqueProdutoResponseDTO;
import com.confeccontrol.service.EstoqueProdutoService;

@RestController
@RequestMapping("/estoque-produtos")
public class EstoqueProdutoController {

    private final EstoqueProdutoService estoqueProdutoService;

    public EstoqueProdutoController(EstoqueProdutoService estoqueProdutoService) {
        this.estoqueProdutoService = estoqueProdutoService;
    }

    @GetMapping
    public List<EstoqueProdutoResponseDTO> listar() {
        return estoqueProdutoService.listar();
    }

    @GetMapping("/buscar")
    public List<EstoqueProdutoResponseDTO> buscar(
            @RequestParam(required = false) String termo) {

        return estoqueProdutoService.buscar(termo);
    }

    @GetMapping("/{id}")
    public EstoqueProdutoResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return estoqueProdutoService.buscarPorId(id);
    }

}
