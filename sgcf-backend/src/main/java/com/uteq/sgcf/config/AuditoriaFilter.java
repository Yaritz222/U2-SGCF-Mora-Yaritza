package com.uteq.sgcf.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class AuditoriaFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String metodo = request.getMethod();
        String uri = request.getRequestURI();
        String ip = request.getRemoteAddr();

        System.out.println("[FILTER - AUDITORÍA] " + LocalDateTime.now()
                + " | Método: " + metodo
                + " | URI: " + uri
                + " | IP: " + ip);

        filterChain.doFilter(request, response);
    }
}