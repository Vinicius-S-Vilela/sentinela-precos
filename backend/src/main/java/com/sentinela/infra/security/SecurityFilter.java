package com.sentinela.infra.security;

import com.sentinela.domain.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    TokenService tokenService;
    @Autowired
    UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        
        System.out.println("--- INICIANDO FILTRO DE SEGURANÇA ---");
        System.out.println("Requisição para: " + request.getRequestURI());

        var token = this.recoverToken(request);
        
        if(token != null){
            System.out.println("1. Token encontrado no Header: " + token);
            
            var login = tokenService.validateToken(token);
            System.out.println("2. Login extraído do token: " + login);

            if(login != null && !login.isEmpty()){
                UserDetails user = userRepository.findByLogin(login);

                if (user != null) {
                    System.out.println("3. Usuário encontrado no banco: " + user.getUsername());
                    
                    var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    System.out.println("4. Autenticação forçada no Contexto do Spring!");
                } else {
                    System.out.println("ERRO: Usuário '" + login + "' não encontrado no banco de dados!");
                }
            } else {
                System.out.println("ERRO: Token inválido ou expirado (validateToken retornou vazio)");
            }
        } else {
            System.out.println("AVISO: Nenhum token encontrado nesta requisição (pode ser login/register público)");
        }
        
        System.out.println("--- FIM DO FILTRO ---");
        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request){
        var authHeader = request.getHeader("Authorization");
        if(authHeader == null) return null;
        return authHeader.replace("Bearer ", "");
    }
}