package com.example.viajesajt.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.support.RequestContextUtils;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        Object usuarioId = session != null ? session.getAttribute("usuarioId") : null;
        String rol = session != null ? (String) session.getAttribute("usuarioRol") : null;

        if (usuarioId == null) {
            agregarFlashError(request, response, "Debes iniciar sesión para acceder a esa sección.");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        if (uri.startsWith(request.getContextPath() + "/admin")) {
            boolean rutaVolverAdmin = uri.equals(request.getContextPath() + "/admin/volver-admin");
            boolean enModoSoporte = session != null && Boolean.TRUE.equals(session.getAttribute("esImpersonado"));
            if (!"ADMINISTRADOR".equals(rol) && !(rutaVolverAdmin && enModoSoporte)) {
                agregarFlashError(request, response, "Acceso denegado: esta sección es exclusiva para administradores.");
                response.sendRedirect(request.getContextPath() + "/");
                return false;
            }
        }
        return true;
    }

    private void agregarFlashError(HttpServletRequest request, HttpServletResponse response, String mensaje) {
        FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);
        if (flashMapManager != null) {
            FlashMap flashMap = new FlashMap();
            flashMap.put("error", mensaje);
            flashMapManager.saveOutputFlashMap(flashMap, request, response);
        }
    }
}
