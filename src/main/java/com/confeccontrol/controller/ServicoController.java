package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.ServicoRequestDTO;
import com.confeccontrol.dto.request.ServicoSituacaoRequestDTO;
import com.confeccontrol.dto.response.ServicoResponseDTO;
import com.confeccontrol.service.ServicoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @GetMapping
    public List<ServicoResponseDTO> listar() {
        return servicoService.listar();
    }

    @GetMapping("/{id}")
    public ServicoResponseDTO buscarPorId(@PathVariable Integer id) {
        return servicoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ServicoResponseDTO> salvar(
            @Valid @RequestBody ServicoRequestDTO dto) {

        ServicoResponseDTO servicoSalvo = servicoService.salvar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(servicoSalvo);
    }

    @PutMapping("/{id}")
    public ServicoResponseDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ServicoRequestDTO dto) {

        return servicoService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/situacao")
    public ServicoResponseDTO alterarSituacao(
            @PathVariable Integer id,
            @Valid @RequestBody ServicoSituacaoRequestDTO dto) {
        return servicoService.alterarSituacao(id, dto.ativo());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        servicoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
