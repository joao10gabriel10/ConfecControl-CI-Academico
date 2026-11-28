package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.ProducaoServicoRequestDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO;
import com.confeccontrol.service.ProducaoServicoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/producao-servicos")
public class ProducaoServicoController {

    private final ProducaoServicoService producaoServicoService;

    public ProducaoServicoController(ProducaoServicoService producaoServicoService) {
        this.producaoServicoService = producaoServicoService;
    }

    @GetMapping
    public List<ProducaoServicoResponseDTO> listar() {
        return producaoServicoService.listar();
    }

    @GetMapping("/{id}")
    public ProducaoServicoResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return producaoServicoService.buscarPorId(id);
    }

    @GetMapping("/producao/{id}")
    public List<ProducaoServicoResponseDTO> listarPorProducao(
            @PathVariable Integer id) {

        return producaoServicoService.listarPorProducao(id);
    }

    @PostMapping
    public ResponseEntity<ProducaoServicoResponseDTO> salvar(
            @Valid @RequestBody ProducaoServicoRequestDTO dto) {

        ProducaoServicoResponseDTO producaoServicoSalva = producaoServicoService.salvar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(producaoServicoSalva);
    }

    @PutMapping("/{id}")
    public ProducaoServicoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProducaoServicoRequestDTO dto) {

        return producaoServicoService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id) {

        producaoServicoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
