package com.vantix.ui;

import com.vantix.dto.AuditoriaDTO;
import com.vantix.service.AuditoriaService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Registro de auditoría: solo ADMIN. */
@Route(value = "app/auditoria", layout = MainLayout.class)
@PageTitle("Vantix · Auditoría")
@AnonymousAllowed
public class AuditoriaView extends VerticalLayout implements BeforeEnterObserver {

    private final AuditoriaService auditoria;
    private final Grid<AuditoriaDTO> grid = new Grid<>();

    public AuditoriaView(AuditoriaService auditoria) {
        this.auditoria = auditoria;
        setPadding(true);
        setSpacing(true);

        grid.setWidthFull();
        grid.addColumn(a -> UiUtil.fecha(a.fecha())).setHeader("Fecha").setAutoWidth(true);
        grid.addColumn(a -> a.usuario() == null ? "-" : a.usuario()).setHeader("Usuario").setAutoWidth(true);
        grid.addColumn(AuditoriaDTO::evento).setHeader("Evento").setAutoWidth(true);
        grid.addColumn(a -> a.ejecucionId() == null ? "-" : a.ejecucionId().toString())
                .setHeader("Ejecución").setAutoWidth(true);
        grid.addColumn(a -> a.detalle() == null ? "" : a.detalle()).setHeader("Detalle");

        add(new H1("Auditoría"),
                new Paragraph("Solo administradores. Registro de inserción: quién, qué y cuándo."),
                grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
            return;
        }
        if (!UiSesion.esAdmin()) {
            UiUtil.notificar("Acceso solo para administradores");
            event.rerouteTo(PanelView.class);
            return;
        }
        try {
            grid.setItems(UiSesion.comoUsuario(auditoria::listar));
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }
}
