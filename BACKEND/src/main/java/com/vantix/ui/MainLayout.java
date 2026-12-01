package com.vantix.ui;

import com.vantix.dto.LoginResponse;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Estructura común: barra superior, menú lateral y control de sesión. */
@AnonymousAllowed
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();

        H1 titulo = new H1("VANTIX");
        titulo.getStyle().set("font-size", "1.25rem").set("margin", "0");

        LoginResponse sesion = UiSesion.obtener();
        Span usuario = new Span(sesion != null ? sesion.nombre() : "");
        usuario.getStyle().set("font-size", "0.9rem");

        Button salir = new Button("Salir", e -> {
            UiSesion.cerrar();
            getUI().ifPresent(ui -> ui.navigate(LoginView.class));
        });
        salir.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout derecha = new HorizontalLayout(usuario, salir);
        derecha.setJustifyContentMode(JustifyContentMode.END);
        derecha.setAlignItems(Alignment.CENTER);

        HorizontalLayout barra = new HorizontalLayout(toggle, titulo, derecha);
        barra.setWidthFull();
        barra.setAlignItems(Alignment.CENTER);
        barra.expand(derecha);
        addToNavbar(barra);

        VerticalLayout menu = new VerticalLayout();
        menu.setPadding(false);
        menu.setSpacing(false);
        menu.add(new RouterLink("Panel", PanelView.class));
        menu.add(new RouterLink("Acciones", AccionesView.class));
        menu.add(new RouterLink("Motores", MotoresView.class));
        menu.add(new RouterLink("Historial", HistorialView.class));
        if (UiSesion.esAdmin()) {
            menu.add(new RouterLink("Auditoría", AuditoriaView.class));
        }
        addToDrawer(menu);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
        }
    }
}
