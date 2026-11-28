package com.confeccontrol.controller;

import java.util.List;
import com.confeccontrol.dto.response.EtapaOperacionalResponseDTO;
import com.confeccontrol.service.ConsultaMeuSetorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/meu-setor")
public class MeuSetorController {
    private final ConsultaMeuSetorService service;
    public MeuSetorController(ConsultaMeuSetorService service) { this.service = service; }

    @GetMapping("/producoes")
    public List<EtapaOperacionalResponseDTO> listar() { return service.listar(); }

    @GetMapping("/etapas/{id}")
    public EtapaOperacionalResponseDTO detalhar(@PathVariable Integer id) { return service.detalhar(id); }
}
