package com.portaldemo.service;

import com.portaldemo.model.Proposta;
import com.portaldemo.model.StatusProposta;
import com.portaldemo.repository.PropostaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PropostaService {

    private final PropostaRepository propostaRepository;

    public PropostaService(PropostaRepository propostaRepository) {
        this.propostaRepository = propostaRepository;
    }

    public List<Proposta> listarTodas() {
        return propostaRepository.findAll();
    }

    public Proposta salvarProposta(Proposta proposta) {
        return propostaRepository.save(proposta);
    }

    public Proposta atualizarStatus(Long id, StatusProposta novoStatus){
        Proposta proposta = propostaRepository.findById(id) //busca proposta do banco
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com o ID: " + id));

        proposta.setStatus(novoStatus); //atualiza campo status
        return propostaRepository.save(proposta); //salva alteração no banco

    }

    public void deletarProposta(Long id) {
        // 1. Verificamos se o ID existe antes de tentar deletar
        if (!propostaRepository.existsById(id)) {
            throw new RuntimeException("Não é possível deletar: Pedido não encontrado com o ID: " + id);
        }

        // 2. Se existe, deletamos
        propostaRepository.deleteById(id);
    }


}



