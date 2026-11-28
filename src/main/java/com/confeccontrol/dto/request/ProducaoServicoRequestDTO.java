package com.confeccontrol.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Contrato administrativo legado. Campos operacionais/históricos não são graváveis por este DTO. */
public class ProducaoServicoRequestDTO {

    @NotNull(message = "A produção é obrigatória.")
    private Integer idProducao;

    @NotNull(message = "O serviço é obrigatório.")
    private Integer idServico;

    @NotNull(message = "A data de início é obrigatória.")
    private LocalDate dataInicio;

    private LocalDate dataFim;

    @NotBlank(message = "O status da etapa é obrigatório.")
    private String status;

    public ProducaoServicoRequestDTO() {
    }

    public Integer getIdProducao() {
        return idProducao;
    }

    public void setIdProducao(Integer idProducao) {
        this.idProducao = idProducao;
    }

    public Integer getIdServico() {
        return idServico;
    }

    public void setIdServico(Integer idServico) {
        this.idServico = idServico;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
