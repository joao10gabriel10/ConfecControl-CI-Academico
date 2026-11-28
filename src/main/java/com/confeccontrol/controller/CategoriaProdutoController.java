package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.confeccontrol.dto.request.CategoriaProdutoRequestDTO;
import com.confeccontrol.dto.response.CategoriaProdutoResponseDTO;
import com.confeccontrol.service.CategoriaProdutoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/categorias")
public class CategoriaProdutoController {

    private final CategoriaProdutoService categoriaProdutoService;

    public CategoriaProdutoController(
            CategoriaProdutoService categoriaProdutoService) {
        this.categoriaProdutoService = categoriaProdutoService;
    }

    @GetMapping
    public List<CategoriaProdutoResponseDTO> listar() {
        return categoriaProdutoService.listar();
    }

    @GetMapping("/buscar")
    public List<CategoriaProdutoResponseDTO> buscar(
            @RequestParam(required = false) String termo) {
        return categoriaProdutoService.buscar(termo);
    }

    @GetMapping("/{id}")
    public CategoriaProdutoResponseDTO buscarPorId(
            @PathVariable Integer id) {
        return categoriaProdutoService.buscarPorId(id);
    }

    @PostMapping
    public CategoriaProdutoResponseDTO salvar(
            @Valid @RequestBody CategoriaProdutoRequestDTO dto) {
        return categoriaProdutoService.salvar(dto);
    }

    @PutMapping("/{id}")
    public CategoriaProdutoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CategoriaProdutoRequestDTO dto) {
        return categoriaProdutoService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id) {
        categoriaProdutoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}