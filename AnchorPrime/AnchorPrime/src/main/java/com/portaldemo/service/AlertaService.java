package com.portaldemo.service;

import com.portaldemo.model.Alerta;
import com.portaldemo.repository.AlertaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AlertaService {

    private final AlertaRepository alertaRepository;

    public AlertaService(AlertaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    public Alerta criar(Long pedidoId, String mensagem) {
        Alerta alerta = new Alerta();
        alerta.setPedidoId(pedidoId);
        alerta.setMensagem(mensagem);
        return alertaRepository.save(alerta);
    }

    public List<Alerta> listarPendentes() {
        return alertaRepository.findByVistoFalseOrderByCriadoEmDesc();
    }

    public long contarPendentes() {
        return alertaRepository.countByVistoFalse();
    }

    public void marcarTodosComoVistos() {
        List<Alerta> alertas = alertaRepository.findByVistoFalseOrderByCriadoEmDesc();
        for (Alerta alerta : alertas) {
            alerta.setVisto(true);
        }
        alertaRepository.saveAll(alertas);
    }
}



