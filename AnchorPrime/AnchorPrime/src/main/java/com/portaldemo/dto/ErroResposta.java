package com.portaldemo.dto;

import java.time.LocalDateTime;

public class ErroResposta {
    private LocalDateTime timestamp;
    private String mensagem;
    private int status;

    public ErroResposta(String mensagem, int status){
        this.timestamp = LocalDateTime.now();
        this.mensagem = mensagem;
        this.status = status;
    }

    public LocalDateTime getTimestamp() {return timestamp;}
    public String getMensagem() {return mensagem;}
    public int getStatus() {return status;}
}



