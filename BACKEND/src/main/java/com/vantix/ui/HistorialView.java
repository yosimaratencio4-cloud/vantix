package com.vantix.ui;

import com.vantix.dto.EjecucionDTO;
import com.vantix.service.EjecucionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.List;

/** Historial completo de ejecuciones del usuario (o de todos si es ADMIN). */
@Route(value = "app/historial", layout = MainLayout.class)
@PageTitle("Vantix · Historial")
@AnonymousAllowed
public class HistorialView extends VerticalLayout implements BeforeEnterObserver {

    private final EjecucionService ejecuciones;
    private final Grid<EjecucionDTO> grid = new Grid<>();

    public HistorialView(EjecucionService ejecuciones) {
        this.ejecuciones = ejecuciones;
        setPadding(true);
        setSpacing(true);

        grid.setWidthFull();
        grid.addColumn(EjecucionDTO::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(EjecucionDTO::codigoAccion).setHeader("Acción").setAutoWidth(true);
        grid.addComponentColumn(e -> UiUtil.estado(e.estado())).setHeader("Estado").setAutoWidth(true);
        grid.addColumn(e -> UiUtil.fecha(e.solicitadaEn())).setHeader("Solicitada").setAutoWidth(true);
        grid.addColumn(e -> UiUtil.fecha(e.terminadaEn())).setHeader("Terminada").setAutoWidth(true);
        grid.addComponentColumn(e -> new Button("Abrir",
                ev -> getUI().ifPresent(ui -> ui.navigate(EjecucionView.class, e.id())))).setHeader("");

        add(new H1("Historial de ejecuciones"), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
            return;
        }
        try {
            List<EjecucionDTO> lista = UiSesion.comoUsuario(ejecuciones::listar);
            grid.setItems(lista);
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }
}
