package com.confeccontrol.dto.response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.confeccontrol.model.RecebimentoConta;
public record RecebimentoResponseDTO(Long id, Integer idContaReceber, BigDecimal valor, LocalDate dataRecebimento, String formaRecebida, LocalDateTime dataRegistro, Long idUsuario) {
    public static RecebimentoResponseDTO from(RecebimentoConta r) { return new RecebimentoResponseDTO(r.getId(),r.getConta().getIdContaReceber(),r.getValor(),r.getDataRecebimento(),r.getFormaRecebida(),r.getDataRegistro(),r.getIdUsuario()); }
}
