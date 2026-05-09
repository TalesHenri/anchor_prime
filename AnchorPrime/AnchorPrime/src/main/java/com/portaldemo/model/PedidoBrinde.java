package com.portaldemo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Entity
@Table(name = "pedidos_brinde")
public class PedidoBrinde {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String proposito;

    @Column(nullable = false, length = 120)
    private String solicitante;

    @Column(name = "solicitante_id", nullable = false)
    private Long solicitanteId;

    @Column(name = "solicitado_em", nullable = false)
    private LocalDateTime solicitadoEm;

    @Column(name = "mes_solicitado", nullable = false, length = 30)
    private String mesSolicitado;

    @Column(nullable = false, length = 120)
    private String marca;

    @Column(nullable = false, length = 160)
    private String item;

    @Column(length = 80)
    private String cor;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "valor_unitario", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "valor_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "data_entrega")
    private LocalDate dataEntrega;

    @Column(name = "data_evento")
    private LocalDate dataEvento;

    @Column(name = "data_status")
    private LocalDate dataStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pedido", nullable = false, length = 30)
    private StatusPedido statusPedido = StatusPedido.PENDENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", nullable = false, length = 30)
    private StatusPagamento statusPagamento = StatusPagamento.PENDENTE;

    @Column(name = "atualizado_por", length = 120)
    private String atualizadoPor;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    public void prePersist() {
        if (solicitadoEm == null) {
            solicitadoEm = LocalDateTime.now();
        }
        if (mesSolicitado == null || mesSolicitado.isBlank()) {
            Month mes = solicitadoEm.getMonth();
            mesSolicitado = mes.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("pt-BR"));
        }
        recalcularTotal();
    }

    @PreUpdate
    public void preUpdate() {
        recalcularTotal();
    }

    public void recalcularTotal() {
        if (quantidade != null && valorUnitario != null) {
            valorTotal = valorUnitario.multiply(BigDecimal.valueOf(quantidade));
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }
    public String getSolicitante() { return solicitante; }
    public void setSolicitante(String solicitante) { this.solicitante = solicitante; }
    public Long getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(Long solicitanteId) { this.solicitanteId = solicitanteId; }
    public LocalDateTime getSolicitadoEm() { return solicitadoEm; }
    public void setSolicitadoEm(LocalDateTime solicitadoEm) { this.solicitadoEm = solicitadoEm; }
    public String getMesSolicitado() { return mesSolicitado; }
    public void setMesSolicitado(String mesSolicitado) { this.mesSolicitado = mesSolicitado; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDate dataEntrega) { this.dataEntrega = dataEntrega; }
    public LocalDate getDataEvento() { return dataEvento; }
    public void setDataEvento(LocalDate dataEvento) { this.dataEvento = dataEvento; }
    public LocalDate getDataStatus() { return dataStatus; }
    public void setDataStatus(LocalDate dataStatus) { this.dataStatus = dataStatus; }
    public StatusPedido getStatusPedido() { return statusPedido; }
    public void setStatusPedido(StatusPedido statusPedido) { this.statusPedido = statusPedido; }
    public StatusPagamento getStatusPagamento() { return statusPagamento; }
    public void setStatusPagamento(StatusPagamento statusPagamento) { this.statusPagamento = statusPagamento; }
    public String getAtualizadoPor() { return atualizadoPor; }
    public void setAtualizadoPor(String atualizadoPor) { this.atualizadoPor = atualizadoPor; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}



