package com.banking.main.filter;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import com.banking.main.util.JwtUtil;

import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter
        implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;
    
    
    @PostConstruct
    public void init() {

        System.out.println(
                "JwtAuthenticationFilter Loaded"
        );
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String path = exchange.getRequest()
                .getURI()
                .getPath();

        System.out.println("Incoming Request: " + path);

        // ======================================
        // PUBLIC APIs
        // ======================================

        if (path.startsWith("/auth/")
                || path.startsWith("/eureka")) {

            return chain.filter(exchange);
        }

        // ======================================
        // GET AUTH HEADER
        // ======================================

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        
        System.out.println("Auth Header: " + authHeader);

        // ======================================
        // TOKEN MISSING
        // ======================================

        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {
        	
        	System.out.println("Bearer Token Missing");

            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);
            
          

            return exchange.getResponse()
                    .setComplete();
        }

        // ======================================
        // EXTRACT TOKEN
        // ======================================

        String token = authHeader.substring(7);
        
        System.out.println("Token: " + token);

        // ======================================
        // VALIDATE TOKEN
        // ======================================
        
        // VALIDATE TOKEN
        boolean isValid = jwtUtil.validateToken(token);

        System.out.println("Is Token Valid: " + isValid);

        if (!isValid) {

            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);

            return exchange.getResponse()
                    .setComplete();
        }

        // ======================================
        // EXTRACT ROLE
        // ======================================

        String role = jwtUtil.extractRole(token);

        System.out.println("User Role: " + role);

        // ======================================
        // ADMIN APIs
        // ======================================

        if (path.startsWith("/admin/")
                && !role.equals("ADMIN")) {

            exchange.getResponse()
                    .setStatusCode(HttpStatus.FORBIDDEN);

            return exchange.getResponse()
                    .setComplete();
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {

        return -1;
    }
}