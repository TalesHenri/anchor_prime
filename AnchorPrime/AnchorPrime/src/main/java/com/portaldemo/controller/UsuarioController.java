package com.portaldemo.controller;

import com.portaldemo.dto.CadastroAbertoRequest;
import com.portaldemo.model.Usuario;
import com.portaldemo.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarUsuarios();
    }

    @PostMapping
    public Usuario criarFornecedor(@RequestBody CadastroAbertoRequest request, Authentication authentication) {
        Usuario logado = usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));
        return usuarioService.cadastrarUsuarioFornecedor(
                request.getNome(),
                request.getEmail(),
                request.getTelefone(),
                request.getCpf(),
                request.getSenha(),
                logado
        );
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id, Authentication authentication) {
        Usuario logado = usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));
        usuarioService.excluirUsuario(id, logado);
    }
}



