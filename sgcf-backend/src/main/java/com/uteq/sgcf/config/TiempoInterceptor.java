package com.uteq.sgcf.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TiempoInterceptor implements HandlerInterceptor {

    private static final String INICIO_TIEMPO = "tiempoInicioMs";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(INICIO_TIEMPO, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object atributoInicio = request.getAttribute(INICIO_TIEMPO);
        if (atributoInicio instanceof Long inicio) {
            long duracionMs = System.currentTimeMillis() - inicio;
            System.out.println("[INTERCEPTOR - TIEMPO] "
                    + request.getMethod() + " " + request.getRequestURI()
                    + " -> Estado: " + response.getStatus()
                    + " | Tiempo: " + duracionMs + " ms");
        }
    }
}