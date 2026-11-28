package com.confeccontrol.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.confeccontrol.dto.request.ContaReceberRequestDTO;
import com.confeccontrol.dto.response.ContaReceberResponseDTO;
import com.confeccontrol.service.ContaReceberService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/contas-receber")
public class ContaReceberController {
    private final ContaReceberService contaReceberService;
    private final com.confeccontrol.service.RecebimentoService recebimentos;

    public ContaReceberController(ContaReceberService contaReceberService, com.confeccontrol.service.RecebimentoService recebimentos) {
        this.contaReceberService = contaReceberService;
        this.recebimentos = recebimentos;
    }

    @GetMapping("/{id}/recebimentos")
    public java.util.List<com.confeccontrol.dto.response.RecebimentoResponseDTO> recebimentos(@PathVariable Integer id) { return recebimentos.listar(id); }

    @GetMapping("/recebimentos")
    public java.util.List<com.confeccontrol.dto.response.RecebimentoResponseDTO> todosRecebimentos() { return recebimentos.listarTodos(); }

    @PostMapping("/{id}/recebimentos")
    public ResponseEntity<com.confeccontrol.dto.response.RecebimentoResponseDTO> receber(@PathVariable Integer id,
            @Valid @RequestBody com.confeccontrol.dto.request.RecebimentoRequestDTO dto,
            @RequestHeader(value="Idempotency-Key", required=false) String chave,
            @org.springframework.security.core.annotation.AuthenticationPrincipal com.confeccontrol.security.UsuarioPrincipal usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recebimentos.registrar(id, dto, chave, usuario));
    }

    @GetMapping
    public List<ContaReceberResponseDTO> listar() {
        return contaReceberService.listar();
    }

    @GetMapping("/buscar")
    public List<ContaReceberResponseDTO> buscar(@RequestParam(required = false) String termo) {
        return contaReceberService.buscar(termo);
    }

    @GetMapping("/{id}")
    public ContaReceberResponseDTO buscarPorId(@PathVariable Integer id) {
        return contaReceberService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<ContaReceberResponseDTO> salvar(
            @Valid @RequestBody ContaReceberRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contaReceberService.salvar(dto));
    }

    @PutMapping("/{id}")
    public ContaReceberResponseDTO atualizar(@PathVariable Integer id,
            @Valid @RequestBody ContaReceberRequestDTO dto) {
        return contaReceberService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        contaReceberService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
