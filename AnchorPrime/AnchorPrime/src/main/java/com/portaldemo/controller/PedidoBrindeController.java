package com.portaldemo.controller;

import com.portaldemo.dto.AlterarPagamentoRequest;
import com.portaldemo.dto.AlterarStatusPedidoRequest;
import com.portaldemo.dto.PedidoBrindeRequest;
import com.portaldemo.model.PedidoBrinde;
import com.portaldemo.model.Usuario;
import com.portaldemo.service.PedidoBrindeService;
import com.portaldemo.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoBrindeController {

    private final PedidoBrindeService pedidoService;
    private final UsuarioService usuarioService;

    public PedidoBrindeController(PedidoBrindeService pedidoService, UsuarioService usuarioService) {
        this.pedidoService = pedidoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<PedidoBrinde> listar() {
        return pedidoService.listar();
    }

    @GetMapping("/historico")
    public List<PedidoBrinde> historico(@RequestParam(required = false) Integer ano) {
        return pedidoService.listarHistorico(ano);
    }

    @PostMapping
    public PedidoBrinde criar(@RequestBody PedidoBrindeRequest request, Authentication authentication) {
        return pedidoService.criar(request, usuarioLogado(authentication));
    }

    @PutMapping("/{id}")
    public PedidoBrinde alterar(@PathVariable Long id, @RequestBody PedidoBrindeRequest request, Authentication authentication) {
        return pedidoService.alterar(id, request, usuarioLogado(authentication));
    }

    @PatchMapping("/{id}/status")
    public PedidoBrinde alterarStatus(@PathVariable Long id, @RequestBody AlterarStatusPedidoRequest request, Authentication authentication) {
        return pedidoService.alterarStatus(id, request.getStatusPedido(), request.getDataStatus(), usuarioLogado(authentication));
    }

    @PatchMapping("/{id}/pagamento")
    public PedidoBrinde alterarPagamento(@PathVariable Long id, @RequestBody AlterarPagamentoRequest request, Authentication authentication) {
        return pedidoService.alterarPagamento(id, request.getStatusPagamento(), usuarioLogado(authentication));
    }

    private Usuario usuarioLogado(Authentication authentication) {
        return usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));
    }
}



