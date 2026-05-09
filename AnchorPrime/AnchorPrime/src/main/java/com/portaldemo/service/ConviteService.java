package com.portaldemo.service;

import com.portaldemo.model.Convite;
import com.portaldemo.model.ConviteStatus;
import com.portaldemo.model.Role;
import com.portaldemo.repository.ConviteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConviteService {

    private final ConviteRepository conviteRepository;

    public ConviteService(ConviteRepository conviteRepository) {
        this.conviteRepository = conviteRepository;
    }

    public Convite criarConvite(String email, Role role) {
        Convite convite = new Convite();

        convite.setEmail(email);
        convite.setRole(role);
        convite.setStatus(ConviteStatus.PENDENTE);

        // token único e difícil de adivinhar
        convite.setToken(UUID.randomUUID().toString());

        // convite expira em 48 horas
        convite.setExpiraEm(LocalDateTime.now().plusHours(48));

        return conviteRepository.save(convite);
    }

    public Optional<Convite> buscarPorToken(String token) {
        return conviteRepository.findByToken(token);
    }

    public boolean conviteValido(String token) {
        Optional<Convite> conviteOpt = buscarPorToken(token);

        if (conviteOpt.isEmpty()) {
            return false;
        }

        Convite convite = conviteOpt.get();

        if (convite.getStatus() != ConviteStatus.PENDENTE) {
            return false;
        }

        if (convite.getExpiraEm().isBefore(LocalDateTime.now())) {
            return false;
        }

        return true;
    }

}



