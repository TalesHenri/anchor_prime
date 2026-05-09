package com.portaldemo.security;

import com.portaldemo.service.UsuarioUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1) Pega o header Authorization
        String authHeader = request.getHeader("Authorization");

        // 2) Se não tem header ou não começa com "Bearer ", não tem JWT aqui -> segue a requisição normal
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3) Extrai o token (tudo depois de "Bearer ")
        String token = authHeader.substring(7);

        // 4) Valida o token (assinatura/expiração)
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 5) Pega o "subject" do token (no nosso caso será o email)
        String email = jwtService.extractSubject(token);

        // 6) Se já tem autenticação no contexto, não precisa setar de novo
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 7) Carrega o usuário do banco via UserDetailsService (você já tem isso pronto)
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // 8) Cria um objeto de autenticação para o Spring Security
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            // 9) Anexa detalhes da requisição (IP, sessão, etc)
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 10) “Loga” o usuário no contexto do Spring Security
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 11) Continua o fluxo normal da requisição
        filterChain.doFilter(request, response);
    }
}



