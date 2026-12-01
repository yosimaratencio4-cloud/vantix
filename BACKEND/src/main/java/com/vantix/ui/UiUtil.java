package com.vantix.ui;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/** Pequeños helpers de presentación compartidos por las vistas Vaadin. */
public final class UiUtil {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private UiUtil() {
    }

    public static Span estado(String estado) {
        Span span = new Span(estado == null ? "-" : estado);
        span.getElement().getThemeList().add("badge");
        span.getStyle().set("font-weight", "600");
        if (estado != null) {
            switch (estado) {
                case "PENDIENTE" -> span.getStyle().set("color", "#b45309");
                case "EJECUTANDO" -> span.getStyle().set("color", "#1d4ed8");
                case "TERMINADA" -> span.getStyle().set("color", "#047857");
                case "ERROR", "TIMEOUT", "RECHAZADA" -> span.getStyle().set("color", "#b91c1c");
                default -> { }
            }
        }
        return span;
    }

    public static Span severidad(String severidad) {
        Span span = new Span(severidad == null ? "-" : severidad);
        span.getElement().getThemeList().add("badge");
        if (severidad != null) {
            switch (severidad) {
                case "CRITICA" -> span.getStyle().set("color", "#7f1d1d").set("font-weight", "700");
                case "ALTA" -> span.getStyle().set("color", "#b91c1c");
                case "MEDIA" -> span.getStyle().set("color", "#b45309");
                case "BAJA" -> span.getStyle().set("color", "#1d4ed8");
                default -> span.getStyle().set("color", "var(--lumo-secondary-text-color)");
            }
        }
        return span;
    }

    public static String fecha(OffsetDateTime fecha) {
        return fecha == null ? "-" : fecha.format(FORMATO);
    }

    public static void notificar(String mensaje) {
        Notification.show(
                mensaje == null || mensaje.isBlank() ? "No se pudo completar la operación" : mensaje,
                4000,
                Notification.Position.MIDDLE);
    }
}
