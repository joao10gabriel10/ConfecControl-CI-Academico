package com.confeccontrol.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import com.confeccontrol.dto.request.SetorRequestDTO;
import com.confeccontrol.dto.response.SetorResponseDTO;
import com.confeccontrol.service.SetorService;

@RestController
@RequestMapping("/setores")
public class SetorController {

    private final SetorService service;

    public SetorController(SetorService service) {
        this.service = service;
    }

    @GetMapping
    public List<SetorResponseDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public SetorResponseDTO buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<SetorResponseDTO> salvar(@Valid @RequestBody SetorRequestDTO dto) {
        SetorResponseDTO resposta = service.salvar(dto);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(resposta.getIdSetor()).toUri()).body(resposta);
    }

    @PutMapping("/{id}")
    public SetorResponseDTO atualizar(@PathVariable Integer id, @Valid @RequestBody SetorRequestDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
