package com.confeccontrol.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="recebimento_conta", uniqueConstraints={@UniqueConstraint(name="uk_recebimento_conta",columnNames="idContaReceber"), @UniqueConstraint(name="uk_recebimento_chave",columnNames="chave")})
public class RecebimentoConta {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="idContaReceber",nullable=false) private ContaReceber conta;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal valor;
    @Column(nullable=false) private LocalDate dataRecebimento;
    @Column(nullable=false, length=32) private String formaRecebida;
    @Column(nullable=false) private LocalDateTime dataRegistro;
    @Column(nullable=false) private Long idUsuario;
    @Column(nullable=false, length=36) private String chave;
    protected RecebimentoConta() {}
    public RecebimentoConta(ContaReceber conta, BigDecimal valor, LocalDate data, String forma, Long usuario, String chave) {
        this.conta=conta; this.valor=valor; this.dataRecebimento=data; this.formaRecebida=forma; this.idUsuario=usuario; this.chave=chave; this.dataRegistro=LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }
    public Long getId() { return id; }
    public ContaReceber getConta() { return conta; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getDataRecebimento() { return dataRecebimento; }
    public String getFormaRecebida() { return formaRecebida; }
    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public Long getIdUsuario() { return idUsuario; }
    public String getChave() { return chave; }
}
