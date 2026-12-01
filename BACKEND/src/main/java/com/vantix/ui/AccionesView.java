package com.vantix.ui;

import com.vantix.dto.AccionDTO;
import com.vantix.dto.EjecucionDTO;
import com.vantix.dto.SolicitudEjecucionRequest;
import com.vantix.service.CatalogoService;
import com.vantix.service.EjecucionService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Catálogo de acciones de la lista blanca. */
@Route(value = "app/acciones", layout = MainLayout.class)
@PageTitle("Vantix · Acciones")
@AnonymousAllowed
public class AccionesView extends VerticalLayout implements BeforeEnterObserver {

    private final CatalogoService catalogo;
    private final EjecucionService ejecuciones;
    private final FlexLayout contenedor = new FlexLayout();

    public AccionesView(CatalogoService catalogo, EjecucionService ejecuciones) {
        this.catalogo = catalogo;
        this.ejecuciones = ejecuciones;
        setPadding(true);
        setSpacing(true);

        contenedor.setWidthFull();
        contenedor.getStyle().set("flex-wrap", "wrap").set("gap", "1rem");

        add(new H1("Catálogo de acciones"),
                new Paragraph("Solo acciones de la lista blanca. El comando exacto se muestra antes de aprobar."),
                contenedor);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
            return;
        }
        cargar();
    }

    private void cargar() {
        try {
            List<AccionDTO> acciones = UiSesion.comoUsuario(catalogo::listarHabilitadas);
            contenedor.removeAll();
            for (AccionDTO accion : acciones) {
                contenedor.add(tarjeta(accion));
            }
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }

    private Component tarjeta(AccionDTO accion) {
        H3 titulo = new H3(accion.codigo());
        titulo.getStyle().set("margin", "0");

        Span meta = new Span("Motor: " + accion.motor() + " · Riesgo: " + accion.riesgo());
        meta.getStyle().set("font-size", "0.85rem").set("color", "var(--lumo-secondary-text-color)");

        Paragraph descripcion = new Paragraph(accion.descripcion());

        VerticalLayout caja = new VerticalLayout(titulo, meta, descripcion);
        caja.setPadding(true);
        caja.setSpacing(false);
        caja.setWidth("320px");
        caja.getStyle().set("box-shadow", "var(--lumo-box-shadow-s)");
        caja.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        caja.getStyle().set("background", "var(--lumo-base-color)");

        TextField ruta = null;
        Object esquema = accion.esquemaParametros();
        if (esquema instanceof Map<?, ?> mapa && mapa.containsKey("ruta")) {
            ruta = new TextField("Ruta a escanear");
            ruta.setPlaceholder("/home/usuario");
            ruta.setWidthFull();
            caja.add(ruta);
        }

        final TextField rutaFinal = ruta;
        Button solicitar = new Button("Solicitar", e -> solicitar(accion, rutaFinal));
        solicitar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        caja.add(solicitar);
        return caja;
    }

    private void solicitar(AccionDTO accion, TextField ruta) {
        Map<String, Object> parametros = new HashMap<>();
        if (ruta != null) {
            parametros.put("ruta", ruta.getValue() == null ? "" : ruta.getValue().trim());
        }
        try {
            EjecucionDTO ejecucion = UiSesion.comoUsuario(
                    () -> ejecuciones.solicitar(new SolicitudEjecucionRequest(accion.id(), parametros)));
            getUI().ifPresent(ui -> ui.navigate(EjecucionView.class, ejecucion.id()));
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }
}
