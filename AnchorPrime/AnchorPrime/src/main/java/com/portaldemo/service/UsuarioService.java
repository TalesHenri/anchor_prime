package com.portaldemo.service;

import com.portaldemo.model.Convite;
import com.portaldemo.model.ConviteStatus;
import com.portaldemo.model.Role;
import com.portaldemo.model.Usuario;
import com.portaldemo.repository.ConviteRepository;
import com.portaldemo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ConviteRepository conviteRepository;
    private final ConviteService conviteService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          ConviteRepository conviteRepository,
                          ConviteService conviteService,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.conviteRepository = conviteRepository;
        this.conviteService = conviteService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cria um usuário a partir de um token de convite válido
     */
    @Transactional
    public Usuario cadastrarUsuarioPorConvite(String token, String nome, String email, String telefone, String cpf, String senha) {

        // 1) Verificar se o convite é válido (existe, pendente, não expirou)
        if (!conviteService.conviteValido(token)) {
            throw new RuntimeException("Convite inválido ou expirado");
        }

        // 2) Buscar convite
        Convite convite = conviteRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Convite não encontrado"));

        // 3) Garantir que o email do cadastro é o mesmo do convite
        if (!convite.getEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("O email do cadastro não corresponde ao email do convite");
        }

        // 4) Garantir que não existe usuário com esse email
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Já existe um usuário com esse email");
        }
        validarTelefoneCpfUnicos(telefone, cpf);

        // 5) Criar usuário
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setTelefone(limpar(telefone));
        usuario.setCpf(limpar(cpf));
        usuario.setEmpresa("Fornecedor Beta");

        // 6) Gerar hash BCrypt da senha e salvar no campo senhaHash
        String hashGerado = passwordEncoder.encode(senha);
        usuario.setSenhaHash(hashGerado);

        usuario.setRole(convite.getRole());
        usuario.setAtivo(true);

        // 7) Salvar usuário
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        // 8) Marcar convite como USADO (impede reutilização)
        convite.setStatus(ConviteStatus.USADO);
        conviteRepository.save(convite);

        return usuarioSalvo;
    }

    public Usuario cadastrarUsuarioCliente(String nome, String email, String telefone, String cpf, String senha) {
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Já existe um usuário com esse email");
        }
        validarTelefoneCpfUnicos(telefone, cpf);

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setTelefone(limpar(telefone));
        usuario.setCpf(limpar(cpf));
        usuario.setEmpresa("Cliente Alpha");
        usuario.setRole(Role.CLIENT);
        usuario.setAtivo(true);
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        return usuarioRepository.save(usuario);
    }

    public Usuario cadastrarUsuarioFornecedor(String nome, String email, String telefone, String cpf, String senha, Usuario usuarioLogado) {
        if (usuarioLogado.getRole() != Role.SUPPLIER_ADMIN) {
            throw new RuntimeException("Somente o perfil principal da Fornecedor Beta pode criar acessos Fornecedor Beta");
        }
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Já existe um usuário com esse email");
        }
        validarTelefoneCpfUnicos(telefone, cpf);

        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setTelefone(limpar(telefone));
        usuario.setCpf(limpar(cpf));
        usuario.setEmpresa("Fornecedor Beta");
        usuario.setRole(Role.SUPPLIER);
        usuario.setAtivo(true);
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario buscarPorIdentificador(String identificador) {
        String valor = identificador == null ? "" : identificador.trim();
        String limpo = limpar(valor);

        return usuarioRepository.findByEmail(valor)
                .or(() -> usuarioRepository.findByTelefone(limpo))
                .or(() -> usuarioRepository.findByCpf(limpo))
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public void excluirUsuario(Long id, Usuario usuarioLogado) {
        if (usuarioLogado.getRole() != Role.SUPPLIER_ADMIN) {
            throw new RuntimeException("Somente o perfil principal da Fornecedor Beta pode excluir acessos");
        }
        if (usuarioLogado.getId().equals(id)) {
            throw new RuntimeException("O perfil principal não pode excluir o próprio acesso");
        }
        usuarioRepository.deleteById(id);
    }

    private void validarTelefoneCpfUnicos(String telefone, String cpf) {
        String telefoneLimpo = limpar(telefone);
        String cpfLimpo = limpar(cpf);
        if (telefoneLimpo != null && usuarioRepository.findByTelefone(telefoneLimpo).isPresent()) {
            throw new RuntimeException("Já existe um usuário com esse telefone");
        }
        if (cpfLimpo != null && usuarioRepository.findByCpf(cpfLimpo).isPresent()) {
            throw new RuntimeException("Já existe um usuário com esse CPF");
        }
    }

    private String limpar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.replaceAll("\\D", "");
    }
}



