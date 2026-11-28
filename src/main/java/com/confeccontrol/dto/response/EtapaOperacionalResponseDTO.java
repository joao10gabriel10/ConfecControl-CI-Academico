package com.confeccontrol.dto.response;

import java.time.LocalDateTime;
import com.confeccontrol.model.StatusProducaoServico;

/** Somente dados operacionais; nenhuma entidade, credencial ou dado pessoal. */
public record EtapaOperacionalResponseDTO(Integer idEtapa, Integer idProducao,
        Integer idProduto, String nomeProduto, String nomeServico, String nomeSetor,
        Integer ordemExecucao, StatusProducaoServico statusOperacional,
        Integer quantidadeRecebida, Integer quantidadeProcessada, Integer quantidadePerdida,
        LocalDateTime dataHoraInicio, LocalDateTime dataHoraConclusao) {
    @com.fasterxml.jackson.annotation.JsonProperty("quantidadeAprovada")
    public Integer quantidadeAprovada() {
        return quantidadeProcessada == null || quantidadePerdida == null
                ? null : quantidadeProcessada - quantidadePerdida;
    }
}
