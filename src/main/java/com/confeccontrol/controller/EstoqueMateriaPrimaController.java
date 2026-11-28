package com.confeccontrol.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.confeccontrol.dto.response.EstoqueMateriaPrimaResponseDTO;
import com.confeccontrol.service.EstoqueMateriaPrimaService;

@RestController
@RequestMapping("/estoques-materias-primas")
public class EstoqueMateriaPrimaController {

    private final EstoqueMateriaPrimaService service;

    public EstoqueMateriaPrimaController(EstoqueMateriaPrimaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<EstoqueMateriaPrimaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstoqueMateriaPrimaResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/materia-prima/{idMateriaPrima}")
    public ResponseEntity<EstoqueMateriaPrimaResponseDTO> buscarPorMateriaPrima(
            @PathVariable Integer idMateriaPrima) {
        return ResponseEntity.ok(service.buscarPorMateriaPrima(idMateriaPrima));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<EstoqueMateriaPrimaResponseDTO>> buscar(
            @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(service.buscar(termo));
    }
}
