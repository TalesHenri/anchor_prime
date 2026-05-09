package com.portaldemo.controller;

import com.portaldemo.model.Convite;
import com.portaldemo.model.Role;
import com.portaldemo.service.ConviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/convites")
public class ConviteController {

    private final ConviteService conviteService;

    public ConviteController(ConviteService conviteService) {
        this.conviteService = conviteService;
    }

    @PostMapping
    public ResponseEntity<Convite> criarConvite(@RequestParam String email,
                                                @RequestParam Role role) {

        Convite conviteCriado = conviteService.criarConvite(email, role);
        return ResponseEntity.ok(conviteCriado);
    }

    @GetMapping("/validar")
    public ResponseEntity<Boolean> validarConvite(@RequestParam String token) {
        boolean valido = conviteService.conviteValido(token);
        return ResponseEntity.ok(valido);
    }
}


