package com.portaldemo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teste")
public class TesteProtegidoController {

    @GetMapping("/protegido")
    public String protegido(Authentication authentication) {
        return "OK, autenticado como: " + authentication.getName();
    }
}




