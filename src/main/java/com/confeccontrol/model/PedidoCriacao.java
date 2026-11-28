package com.confeccontrol.model;

import jakarta.persistence.*;

/** Resultado imutável de uma criação confirmada; gravado na mesma transação do pedido. */
@Entity
@Table(name = "pedido_criacao", uniqueConstraints = @UniqueConstraint(name = "uk_pedido_criacao_usuario_chave", columnNames = {"idUsuario", "chave"}))
public class PedidoCriacao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long idUsuario;
    @Column(nullable = false, length = 36) private String chave;
    @Column(nullable = false, length = 64) private String hashRequisicao;
    @Lob @Column(nullable = false, columnDefinition = "LONGTEXT") private String resposta;
    protected PedidoCriacao() {}
    public PedidoCriacao(Long usuario, String chave, String hash, String resposta) {
        this.idUsuario = usuario; this.chave = chave; this.hashRequisicao = hash; this.resposta = resposta;
    }
    public String getHashRequisicao() { return hashRequisicao; }
    public String getResposta() { return resposta; }
}
