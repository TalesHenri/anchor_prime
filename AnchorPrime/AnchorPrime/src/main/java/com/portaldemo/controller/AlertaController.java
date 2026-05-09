package com.portaldemo.controller;

import com.portaldemo.model.Alerta;
import com.portaldemo.service.AlertaService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping
    public List<Alerta> listarPendentes() {
        return alertaService.listarPendentes();
    }

    @GetMapping("/contador")
    public Map<String, Long> contarPendentes() {
        return Map.of("pendentes", alertaService.contarPendentes());
    }

    @PostMapping("/vistos")
    public void marcarTodosComoVistos() {
        alertaService.marcarTodosComoVistos();
    }
}



