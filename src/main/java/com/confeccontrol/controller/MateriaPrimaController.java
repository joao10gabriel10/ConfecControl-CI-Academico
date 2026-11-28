package com.confeccontrol.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import com.confeccontrol.dto.request.MateriaPrimaRequestDTO;
import com.confeccontrol.dto.response.MateriaPrimaResponseDTO;
import com.confeccontrol.service.MateriaPrimaService;

@RestController
@RequestMapping("/materias-primas")
public class MateriaPrimaController {

    private final MateriaPrimaService service;

    public MateriaPrimaController(MateriaPrimaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MateriaPrimaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<MateriaPrimaResponseDTO>> buscar(
            @RequestParam(required = false) String termo) {
        return ResponseEntity.ok(service.buscar(termo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MateriaPrimaResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<MateriaPrimaResponseDTO> salvar(
            @Valid @RequestBody MateriaPrimaRequestDTO dto) {
        MateriaPrimaResponseDTO salvo = service.salvar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getIdMateriaPrima()).toUri();
        return ResponseEntity.created(location).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MateriaPrimaResponseDTO> atualizar(
            @PathVariable Integer id, @Valid @RequestBody MateriaPrimaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
