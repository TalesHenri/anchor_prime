package com.portaldemo.dto;

public class LoginResponse {

    private String token;
    private String tipo;

    public LoginResponse() {
        // Construtor vazio para o Jackson (caso precise serializar/deserializar)
    }

    public LoginResponse(String token) {
        this.token = token;
        this.tipo = "Bearer";
    }

    public LoginResponse(String token, String tipo) {
        this.token = token;
        this.tipo = tipo;
    }

    public String getToken() {
        // Token JWT que o frontend vai guardar e enviar no Authorization
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        // Normalmente "Bearer"
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}



