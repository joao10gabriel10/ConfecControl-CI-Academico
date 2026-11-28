package com.confeccontrol.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.confeccontrol.dto.request.ConclusaoEtapaRequestDTO;
import com.confeccontrol.dto.response.ProducaoServicoResponseDTO;
import com.confeccontrol.service.OperacaoEtapaService;

/** Perfil na SecurityConfig e setor congelado no service protegem os comandos. */
@RestController
@RequestMapping("/producao-servicos")
public class OperacaoEtapaController {
    private final OperacaoEtapaService service;
    public OperacaoEtapaController(OperacaoEtapaService service) { this.service = service; }

    @PostMapping("/{id}/iniciar")
    public ProducaoServicoResponseDTO iniciar(@PathVariable Integer id) {
        return service.iniciar(id);
    }

    @PostMapping("/{id}/concluir")
    public ProducaoServicoResponseDTO concluir(@PathVariable Integer id,
            @Valid @RequestBody ConclusaoEtapaRequestDTO dto) {
        return service.concluir(id, dto);
    }
}
