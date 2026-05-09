package com.portaldemo.dto;

import com.portaldemo.model.StatusPedido;
import java.time.LocalDate;

public class AlterarStatusPedidoRequest {
    private StatusPedido statusPedido;
    private LocalDate dataStatus;

    public StatusPedido getStatusPedido() { return statusPedido; }
    public void setStatusPedido(StatusPedido statusPedido) { this.statusPedido = statusPedido; }
    public LocalDate getDataStatus() { return dataStatus; }
    public void setDataStatus(LocalDate dataStatus) { this.dataStatus = dataStatus; }
}



