package com.vantix.ui;

import com.vantix.motor.MotorDescriptor;
import com.vantix.motor.MotorRegistry;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/** Motores de ejecución registrados y sus acciones. */
@Route(value = "app/motores", layout = MainLayout.class)
@PageTitle("Vantix · Motores")
@AnonymousAllowed
public class MotoresView extends VerticalLayout implements BeforeEnterObserver {

    private final MotorRegistry motores;
    private final Grid<MotorDescriptor> grid = new Grid<>();

    public MotoresView(MotorRegistry motores) {
        this.motores = motores;
        setPadding(true);
        setSpacing(true);

        grid.setWidthFull();
        grid.addColumn(MotorDescriptor::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(MotorDescriptor::nombre).setHeader("Motor").setAutoWidth(true);
        grid.addColumn(MotorDescriptor::descripcion).setHeader("Descripción");
        grid.addColumn(m -> String.join(", ", m.acciones())).setHeader("Acciones").setAutoWidth(true);

        add(new H1("Motores de ejecución"),
                new Paragraph("Cada motor encapsula una herramienta externa. El catálogo solo elige entre sus acciones."),
                grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
            return;
        }
        grid.setItems(motores.descriptores());
    }
}
