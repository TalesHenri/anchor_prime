package com.portaldemo.model;

import jakarta.persistence.Entity; // Importante: usar Jakarta no Spring Boot 3
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

@Entity // Diz que esta classe é uma tabela no banco de dados
public class Proposta {

    @Id // Define que o 'id' é a chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o ID sozinho (1, 2, 3...)
    private Long id;
    private String nomeCliente;
    private BigDecimal valorTotal;
    private String descricaoPedido;
    @Enumerated(EnumType.STRING)
    private StatusProposta status = StatusProposta.RASCUNHO;

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }

    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }

    public String getDescricaoPedido() { return descricaoPedido; }
    public void setDescricaoPedido(String descricaoPedido) { this.descricaoPedido = descricaoPedido; }

    public StatusProposta getStatus() { return status; }
    public void setStatus(StatusProposta status) { this.status = status; }
}



