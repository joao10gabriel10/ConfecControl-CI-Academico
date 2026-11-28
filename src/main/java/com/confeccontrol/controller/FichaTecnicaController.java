package com.confeccontrol.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import com.confeccontrol.dto.request.FichaTecnicaRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaResponseDTO;
import com.confeccontrol.service.FichaTecnicaService;

@RestController
@RequestMapping("/fichas-tecnicas")
public class FichaTecnicaController {

    private final FichaTecnicaService service;

    public FichaTecnicaController(FichaTecnicaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<FichaTecnicaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FichaTecnicaResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/produto/{idProduto}")
    public ResponseEntity<List<FichaTecnicaResponseDTO>> listarPorProduto(@PathVariable Integer idProduto) {
        return ResponseEntity.ok(service.listarPorProduto(idProduto));
    }

    @GetMapping("/produto/{idProduto}/ativa")
    public ResponseEntity<FichaTecnicaResponseDTO> buscarAtivaPorProduto(@PathVariable Integer idProduto) {
        return ResponseEntity.ok(service.buscarAtivaPorProduto(idProduto));
    }

    @PostMapping
    public ResponseEntity<FichaTecnicaResponseDTO> salvar(@Valid @RequestBody FichaTecnicaRequestDTO dto) {
        FichaTecnicaResponseDTO salvo = service.salvar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getIdFichaTecnica()).toUri();
        return ResponseEntity.created(location).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FichaTecnicaResponseDTO> atualizar(
            @PathVariable Integer id, @Valid @RequestBody FichaTecnicaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
