package com.portaldemo.config;

import com.portaldemo.model.Role;
import com.portaldemo.model.Usuario;
import com.portaldemo.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DadosIniciaisConfig implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DadosIniciaisConfig(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        criarFornecedorAdminSeFaltar();
        criarClienteTesteSeFaltar();
    }

    private void criarFornecedorAdminSeFaltar() {
        if (usuarioRepository.findByEmail("admin@fornecedor.demo").isPresent()) {
            return;
        }

        Usuario adminFornecedor = new Usuario();
        adminFornecedor.setNome("Administrador Demo");
        adminFornecedor.setEmail("admin@fornecedor.demo");
        adminFornecedor.setTelefone(null);
        adminFornecedor.setCpf(null);
        adminFornecedor.setEmpresa("Fornecedor Beta");
        adminFornecedor.setRole(Role.SUPPLIER_ADMIN);
        adminFornecedor.setAtivo(true);
        adminFornecedor.setSenhaHash(passwordEncoder.encode("Demo@12345"));
        usuarioRepository.save(adminFornecedor);
    }

    private void criarClienteTesteSeFaltar() {
        if (usuarioRepository.findByEmail("cliente@demo.local").isPresent()) {
            return;
        }

        Usuario cliente = new Usuario();
        cliente.setNome("Usuario Cliente Demo");
        cliente.setEmail("cliente@demo.local");
        cliente.setTelefone(null);
        cliente.setCpf(null);
        cliente.setEmpresa("Cliente Alpha");
        cliente.setRole(Role.CLIENT);
        cliente.setAtivo(true);
        cliente.setSenhaHash(passwordEncoder.encode("Demo@12345"));
        usuarioRepository.save(cliente);
    }
}

