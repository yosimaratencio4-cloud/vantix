package com.vantix.ui;

import com.vantix.dto.EjecucionDTO;
import com.vantix.service.EjecucionService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/** Panel de estado con contadores y últimas ejecuciones. */
@Route(value = "app/panel", layout = MainLayout.class)
@PageTitle("Vantix · Panel")
@AnonymousAllowed
public class PanelView extends VerticalLayout implements BeforeEnterObserver {

    private final EjecucionService ejecuciones;
    private final Span total = new Span("0");
    private final Span pendientes = new Span("0");
    private final Grid<EjecucionDTO> recientes = new Grid<>();

    public PanelView(EjecucionService ejecuciones) {
        this.ejecuciones = ejecuciones;
        setPadding(true);
        setSpacing(true);

        Component tarjetaTotal = tarjeta("Ejecuciones", total);
        Component tarjetaPendientes = tarjeta("Pendientes de aprobación", pendientes);
        HorizontalLayout tarjetas = new HorizontalLayout(tarjetaTotal, tarjetaPendientes);
        tarjetas.setWidthFull();
        tarjetas.expand(tarjetaTotal, tarjetaPendientes);

        recientes.setWidthFull();
        recientes.addColumn(EjecucionDTO::id).setHeader("ID").setAutoWidth(true);
        recientes.addColumn(EjecucionDTO::codigoAccion).setHeader("Acción").setAutoWidth(true);
        recientes.addComponentColumn(e -> UiUtil.estado(e.estado())).setHeader("Estado").setAutoWidth(true);
        recientes.addColumn(e -> UiUtil.fecha(e.solicitadaEn())).setHeader("Solicitada").setAutoWidth(true);
        recientes.addComponentColumn(e -> abrir(e.id())).setHeader("");

        add(new H1("Estado del equipo"), tarjetas, new H2("Últimas ejecuciones"), recientes);
    }

    private Component tarjeta(String etiqueta, Span valor) {
        Span titulo = new Span(etiqueta);
        titulo.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "0.9rem");
        valor.getStyle().set("font-size", "2rem").set("font-weight", "700");

        VerticalLayout caja = new VerticalLayout(titulo, valor);
        caja.setPadding(true);
        caja.setSpacing(false);
        caja.getStyle().set("box-shadow", "var(--lumo-box-shadow-s)");
        caja.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        caja.getStyle().set("background", "var(--lumo-base-color)");
        return caja;
    }

    private Button abrir(Long id) {
        return new Button("Abrir", e -> getUI().ifPresent(ui -> ui.navigate(EjecucionView.class, id)));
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
            List<EjecucionDTO> lista = UiSesion.comoUsuario(ejecuciones::listar);
            total.setText(String.valueOf(lista.size()));
            pendientes.setText(String.valueOf(
                    lista.stream().filter(e -> "PENDIENTE".equals(e.estado())).count()));
            recientes.setItems(lista.stream().limit(10).toList());
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }
}
