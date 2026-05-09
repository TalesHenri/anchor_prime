package com.portaldemo.dto;

public class LoginRequest {

    private String email;
    private String identificador;
    private String senha;

    public LoginRequest() {
        // Construtor vazio: o Spring/Jackson precisa disso para montar o objeto vindo do JSON
    }

    public LoginRequest(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }

    public String getEmail() {
        // Retorna o email enviado no body do login
        return email;
    }

    public void setEmail(String email) {
        // Permite o Jackson preencher o campo quando receber o JSON
        this.email = email;
    }

    public String getIdentificador() {
        return identificador != null ? identificador : email;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getSenha() {
        // Retorna a senha enviada no body do login
        return senha;
    }

    public void setSenha(String senha) {
        // Permite o Jackson preencher o campo quando receber o JSON
        this.senha = senha;
    }
}



