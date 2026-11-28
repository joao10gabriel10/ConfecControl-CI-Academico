package com.confeccontrol.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import com.confeccontrol.dto.request.*;
import com.confeccontrol.dto.response.FuncionarioResponseDTO;
import com.confeccontrol.service.FuncionarioService;

@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {
    private final FuncionarioService service;
    public FuncionarioController(FuncionarioService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FuncionarioResponseDTO> salvar(@Valid @RequestBody FuncionarioCreateRequestDTO dto) {
        FuncionarioResponseDTO resposta = service.salvar(dto);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(resposta.idFuncionario()).toUri()).body(resposta);
    }

    @GetMapping
    public List<FuncionarioResponseDTO> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public FuncionarioResponseDTO buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }

    @PutMapping("/{id}")
    public FuncionarioResponseDTO atualizar(@PathVariable Long id,
            @Valid @RequestBody FuncionarioUpdateRequestDTO dto) {
        return service.atualizar(id, dto);
    }
}
