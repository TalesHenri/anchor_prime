package com.portaldemo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PedidoBrindeRequest {
    private String proposito;
    private String marca;
    private String item;
    private String cor;
    private Integer quantidade;
    private BigDecimal valorUnitario;
    private LocalDate dataEntrega;
    private LocalDate dataEvento;

    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }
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
    public LocalDate getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDate dataEntrega) { this.dataEntrega = dataEntrega; }
    public LocalDate getDataEvento() { return dataEvento; }
    public void setDataEvento(LocalDate dataEvento) { this.dataEvento = dataEvento; }
}



