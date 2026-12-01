package com.vantix.ui;

import com.vantix.dto.LoginRequest;
import com.vantix.dto.LoginResponse;
import com.vantix.service.AuthService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Inicio de sesión (vista Vaadin). */
@Route("login")
@PageTitle("Vantix · Iniciar sesión")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthService auth;
    private final EmailField correo = new EmailField("Correo");
    private final PasswordField clave = new PasswordField("Clave");
    private final Span aviso = new Span();

    public LoginView(AuthService auth) {
        this.auth = auth;
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 titulo = new H1("Vantix · Beta");
        Paragraph subtitulo = new Paragraph("Auditor de seguridad para técnicos.");

        correo.setRequiredIndicatorVisible(true);
        correo.setWidthFull();
        correo.setAutofocus(true);
        clave.setRequiredIndicatorVisible(true);
        clave.setWidthFull();

        aviso.getStyle().set("color", "var(--lumo-error-text-color)");
        aviso.getStyle().set("min-height", "1.25rem");

        Button entrar = new Button("Entrar", e -> iniciar());
        entrar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        entrar.setWidthFull();
        entrar.addClickShortcut(Key.ENTER);

        VerticalLayout tarjeta = new VerticalLayout(titulo, subtitulo, correo, clave, aviso, entrar);
        tarjeta.setMaxWidth("380px");
        tarjeta.setPadding(true);
        tarjeta.setSpacing(true);
        tarjeta.getStyle().set("box-shadow", "var(--lumo-box-shadow-m)");
        tarjeta.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        tarjeta.getStyle().set("background", "var(--lumo-base-color)");

        add(tarjeta);
    }

    private void iniciar() {
        aviso.setText("");
        try {
            LoginResponse sesion = auth.login(new LoginRequest(correo.getValue().trim(), clave.getValue()));
            UiSesion.guardar(sesion);
            getUI().ifPresent(ui -> ui.navigate(PanelView.class));
        } catch (Exception ex) {
            aviso.setText(ex.getMessage() != null ? ex.getMessage() : "No se pudo iniciar sesión");
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (UiSesion.activa()) {
            event.rerouteTo(PanelView.class);
        }
    }
}
