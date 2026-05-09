package com.portaldemo.controller;

import com.portaldemo.dto.CadastroAbertoRequest;
import com.portaldemo.dto.CadastroPorConviteRequest;
import com.portaldemo.dto.LoginRequest;
import com.portaldemo.dto.LoginResponse;
import com.portaldemo.model.Usuario;
import com.portaldemo.security.JwtService;
import com.portaldemo.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            UsuarioService usuarioService,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioService = usuarioService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<Usuario> cadastrar(@RequestBody CadastroPorConviteRequest request) {

        Usuario usuarioCriado = usuarioService.cadastrarUsuarioPorConvite(
                request.getToken(),
                request.getNome(),
                request.getEmail(),
                request.getTelefone(),
                request.getCpf(),
                request.getSenha()
        );

        return ResponseEntity.ok(usuarioCriado);
    }

    @PostMapping("/cadastro-cliente")
    public ResponseEntity<Usuario> cadastrarCliente(@RequestBody CadastroAbertoRequest request) {
        Usuario usuarioCriado = usuarioService.cadastrarUsuarioCliente(
                request.getNome(),
                request.getEmail(),
                request.getTelefone(),
                request.getCpf(),
                request.getSenha()
        );

        return ResponseEntity.ok(usuarioCriado);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Usuario usuario = usuarioService.buscarPorIdentificador(request.getIdentificador());

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usuario.getEmail(), request.getSenha())
            );

            // ✅ Se chegou aqui, o login deu certo.
            // Agora geramos o JWT usando o email como "subject" do token.
            String token = jwtService.generateToken(usuario.getEmail());

            // Seu LoginResponse já define tipo = "Bearer" automaticamente no construtor de 1 parâmetro.
            return ResponseEntity.ok(new LoginResponse(token));

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body("E-mail ou senha inválidos");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Usuario> me(Authentication authentication) {
        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado"));
        return ResponseEntity.ok(usuario);
    }
}






