package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.ProducaoRequestDTO;
import com.confeccontrol.dto.request.FinalizacaoProducaoRequestDTO;
import com.confeccontrol.dto.request.EncerramentoPerdaTotalRequestDTO;
import com.confeccontrol.dto.response.ProducaoResponseDTO;
import com.confeccontrol.service.ProducaoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/producoes")
public class ProducaoController {

    private final ProducaoService producaoService;

    public ProducaoController(ProducaoService producaoService) {
        this.producaoService = producaoService;
    }

    @GetMapping
    public List<ProducaoResponseDTO> listar() {
        return producaoService.listar();
    }

    @GetMapping("/{id}")
    public ProducaoResponseDTO buscarPorId(
            @PathVariable Integer id) {

        return producaoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ProducaoResponseDTO> salvar(
            @Valid @RequestBody ProducaoRequestDTO dto) {

        ProducaoResponseDTO producaoSalva = producaoService.salvar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(producaoSalva);
    }

    @PutMapping("/{id}")
    public ProducaoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProducaoRequestDTO dto) {

        return producaoService.atualizar(id, dto);
    }

    @PostMapping("/{id}/iniciar")
    public ProducaoResponseDTO iniciar(@PathVariable Integer id) {
        return producaoService.iniciar(id);
    }

    @PostMapping("/{id}/finalizar")
    public ProducaoResponseDTO finalizar(@PathVariable Integer id,
            @Valid @RequestBody FinalizacaoProducaoRequestDTO dto) {
        return producaoService.finalizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Integer id) {

        producaoService.excluir(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/encerrar-perda-total")
    public ProducaoResponseDTO encerrarPorPerdaTotal(@PathVariable Integer id,
            @Valid @RequestBody EncerramentoPerdaTotalRequestDTO dto) {
        return producaoService.encerrarPorPerdaTotal(id, dto);
    }
}
