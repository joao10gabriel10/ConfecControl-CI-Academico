package com.confeccontrol.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.confeccontrol.dto.request.MovimentacaoMateriaPrimaRequestDTO;
import com.confeccontrol.dto.response.MovimentacaoMateriaPrimaResponseDTO;
import com.confeccontrol.service.MovimentacaoMateriaPrimaService;

@RestController
@RequestMapping("/movimentacoes-materias-primas")
public class MovimentacaoMateriaPrimaController {

    private final MovimentacaoMateriaPrimaService service;

    public MovimentacaoMateriaPrimaController(MovimentacaoMateriaPrimaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoMateriaPrimaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoMateriaPrimaResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/materia-prima/{idMateriaPrima}")
    public ResponseEntity<List<MovimentacaoMateriaPrimaResponseDTO>> listarPorMateriaPrima(
            @PathVariable Integer idMateriaPrima) {
        return ResponseEntity.ok(service.listarPorMateriaPrima(idMateriaPrima));
    }

    @PostMapping
    public ResponseEntity<MovimentacaoMateriaPrimaResponseDTO> registrar(
            @Valid @RequestBody MovimentacaoMateriaPrimaRequestDTO request) {
        MovimentacaoMateriaPrimaResponseDTO salvo = service.registrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getIdMovimentacaoMateriaPrima()).toUri();
        return ResponseEntity.created(location).body(salvo);
    }
}
