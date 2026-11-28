package com.confeccontrol.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import com.confeccontrol.dto.request.FichaTecnicaItemRequestDTO;
import com.confeccontrol.dto.response.FichaTecnicaItemResponseDTO;
import com.confeccontrol.service.FichaTecnicaItemService;

@RestController
@RequestMapping("/fichas-tecnicas-itens")
public class FichaTecnicaItemController {

    private final FichaTecnicaItemService service;

    public FichaTecnicaItemController(FichaTecnicaItemService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<FichaTecnicaItemResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FichaTecnicaItemResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/ficha/{idFichaTecnica}")
    public ResponseEntity<List<FichaTecnicaItemResponseDTO>> listarPorFicha(
            @PathVariable Integer idFichaTecnica) {
        return ResponseEntity.ok(service.listarPorFicha(idFichaTecnica));
    }

    @PostMapping
    public ResponseEntity<FichaTecnicaItemResponseDTO> salvar(@Valid @RequestBody FichaTecnicaItemRequestDTO dto) {
        FichaTecnicaItemResponseDTO salvo = service.salvar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(salvo.getIdFichaTecnicaItem()).toUri();
        return ResponseEntity.created(location).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FichaTecnicaItemResponseDTO> atualizar(
            @PathVariable Integer id, @Valid @RequestBody FichaTecnicaItemRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
