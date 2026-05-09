package com.portaldemo.controller;

import com.portaldemo.dto.AlterarStatusPropostaRequest;
import com.portaldemo.model.Proposta;
import com.portaldemo.service.PropostaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/propostas")
public class PropostaController {

    private final PropostaService propostaService;

    public PropostaController(PropostaService propostaService) {
        this.propostaService = propostaService;
    }

    // 1. Método para Listar (Ver o que a Fornecedor Beta já cadastrou)
    @GetMapping
    public List<Proposta> listar() {
        return propostaService.listarTodas();
    }

    // 2. Método para Salvar (Criar um novo pedido da Cliente Alpha)
    @PostMapping
    public Proposta salvar(@RequestBody Proposta proposta) {
        return propostaService.salvarProposta(proposta);
    }

    @PatchMapping("/{id}/status")
    public Proposta alterarStatus(@PathVariable Long id, @RequestBody AlterarStatusPropostaRequest request){
        return propostaService.atualizarStatus(id, request.getStatus());
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id) {
        propostaService.deletarProposta(id);
    }
}



