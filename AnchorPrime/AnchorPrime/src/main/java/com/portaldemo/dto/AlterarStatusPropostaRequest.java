package com.portaldemo.dto;

import com.portaldemo.model.StatusProposta;

public class AlterarStatusPropostaRequest {
    private StatusProposta status;

    public StatusProposta getStatus() {
        return status;
    }

    public void setStatus(StatusProposta status) {
        this.status = status;
    }
}



