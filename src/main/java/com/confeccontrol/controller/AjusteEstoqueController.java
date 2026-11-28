package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.confeccontrol.dto.request.AjusteEstoqueRequestDTO;
import com.confeccontrol.dto.response.AjusteEstoqueResponseDTO;
import com.confeccontrol.service.AjusteEstoqueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ajustes-estoque")
public class AjusteEstoqueController {

    private final AjusteEstoqueService ajusteEstoqueService;

    public AjusteEstoqueController(AjusteEstoqueService ajusteEstoqueService) {
        this.ajusteEstoqueService = ajusteEstoqueService;
    }

    @GetMapping
    public List<AjusteEstoqueResponseDTO> listar() {
        return ajusteEstoqueService.listar();
    }

    @GetMapping("/{id}")
    public AjusteEstoqueResponseDTO buscarPorId(@PathVariable Integer id) {
        return ajusteEstoqueService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<AjusteEstoqueResponseDTO> salvar(
            @Valid @RequestBody AjusteEstoqueRequestDTO dto) {

        AjusteEstoqueResponseDTO ajusteSalvo = ajusteEstoqueService.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ajusteSalvo);
    }

}
