package com.miempresa.tecnologiaventas.com.tecnologiaventas.Config;

import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class RoleAccessInterceptor implements HandlerInterceptor {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/",
            "/Login",
            "/Logout",
            "/InicioSesion/RegistrarUsuario",
            "/InicioSesion/ProveedorRegistrar",
            "/error");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();

        // Recursos estáticos y rutas públicas
        if (path.startsWith("/css/") || path.startsWith("/img/") || path.startsWith("/js/")
                || PUBLIC_PATHS.contains(path)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        String rol = (session != null && session.getAttribute("usuarioRol") != null)
                ? String.valueOf(session.getAttribute("usuarioRol"))
                : null;

        // Si no ha iniciado sesión, redirigir al Login
        if (rol == null) {
            response.sendRedirect("/");
            return false;
        }

        // ADMIN tiene acceso completo
        if ("ADMIN".equals(rol)) {
            return true;
        }

        // Panel principal permitido para todos los roles autenticados
        if ("/General/Inicio".equals(path)) {
            return true;
        }

        // Permisos para USUARIO: Ventas + Historial propio + Ver catálogo de productos
        if ("USUARIO".equals(rol)) {
            if (path.equals("/VentaForm")
                    || path.equals("/CRUDs/VentaForm")
                    || path.equals("/CRUDs/agregarProducto")
                    || path.startsWith("/CRUDs/eliminarDetalle/")
                    || path.equals("/CRUDs/vaciarCarrito")
                    || path.equals("/CRUDs/guardarVenta")
                    || path.equals("/CRUDs/VentaListar")
                    || path.equals("/CRUDs/ProductoListar")) {
                return true;
            }
            response.sendRedirect("/General/Inicio?denied=1");
            return false;
        }

        // Permisos para PROVEEDOR: Gestión de sus productos
        if ("PROVEEDOR".equals(rol)) {
            if (path.equals("/CRUDs/ProductoListar")
                    || path.equals("/CRUDs/ProductoForm")
                    || path.startsWith("/CRUDs/ProductoForm/")
                    || path.startsWith("/CRUDs/eliminarProducto/")) {
                return true;
            }
            response.sendRedirect("/General/Inicio?denied=1");
            return false;
        }

        response.sendRedirect("/General/Inicio?denied=1");
        return false;
    }
}
