package com.confeccontrol.service;

import java.util.List;
import com.confeccontrol.dto.response.EtapaOperacionalResponseDTO;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.repository.ProducaoServicoRepository;
import com.confeccontrol.security.AutorizacaoOperacional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class ConsultaMeuSetorService {
    private final ProducaoServicoRepository etapas;
    private final AutorizacaoOperacional autorizacao;

    public ConsultaMeuSetorService(ProducaoServicoRepository etapas, AutorizacaoOperacional autorizacao) {
        this.etapas = etapas; this.autorizacao = autorizacao;
    }

    public List<EtapaOperacionalResponseDTO> listar() {
        var contexto = autorizacao.identificar();
        return etapas.consultarOperacionais(contexto.idSetor(), null);
    }

    public EtapaOperacionalResponseDTO detalhar(Integer id) {
        var contexto = autorizacao.identificar();
        var setor = etapas.findSetorCongeladoIdById(id).orElseThrow(() ->
                new ResourceNotFoundException("Etapa operacional nao encontrada."));
        contexto.exigirSetor(setor);
        return etapas.consultarOperacionais(contexto.idSetor(), id).stream().findFirst().orElseThrow(() ->
                new ResourceNotFoundException("Etapa operacional nao encontrada."));
    }
}
