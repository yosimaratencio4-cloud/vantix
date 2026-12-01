package com.vantix.ui;

import com.vantix.dto.LoginResponse;
import com.vantix.security.UsuarioPrincipal;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.function.Supplier;

/**
 * Puente entre la sesión de Vaadin y la seguridad de Spring.
 * Guarda el LoginResponse en la VaadinSession y, al invocar servicios,
 * publica temporalmente el UsuarioPrincipal en el SecurityContext para que
 * los servicios existentes (que leen el contexto) funcionen igual que con JWT.
 */
public final class UiSesion {

    private static final String ATRIBUTO = "vantix.sesion";

    private UiSesion() {
    }

    public static void guardar(LoginResponse sesion) {
        VaadinSession.getCurrent().setAttribute(ATRIBUTO, sesion);
    }

    public static LoginResponse obtener() {
        VaadinSession sesion = VaadinSession.getCurrent();
        return sesion == null ? null : (LoginResponse) sesion.getAttribute(ATRIBUTO);
    }

    public static boolean activa() {
        return obtener() != null;
    }

    public static boolean esAdmin() {
        LoginResponse sesion = obtener();
        return sesion != null && "ADMIN".equals(sesion.rol());
    }

    public static void cerrar() {
        VaadinSession sesion = VaadinSession.getCurrent();
        if (sesion != null) {
            sesion.setAttribute(ATRIBUTO, null);
        }
    }

    /** Ejecuta una llamada a servicio con la identidad del usuario de la UI. */
    public static <T> T comoUsuario(Supplier<T> accion) {
        LoginResponse sesion = obtener();
        if (sesion == null) {
            throw new IllegalStateException("No hay sesión iniciada");
        }
        var auth = new UsernamePasswordAuthenticationToken(
                new UsuarioPrincipal(sesion.usuarioId(), null, sesion.rol()),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + sesion.rol())));
        var anterior = SecurityContextHolder.getContext().getAuthentication();
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            return accion.get();
        } finally {
            if (anterior == null) {
                SecurityContextHolder.clearContext();
            } else {
                SecurityContextHolder.getContext().setAuthentication(anterior);
            }
        }
    }
}
