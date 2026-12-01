package com.vantix.ui;

import com.vantix.dto.EjecucionDTO;
import com.vantix.dto.HallazgoDTO;
import com.vantix.service.EjecucionService;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.shared.Registration;

import java.util.List;
import java.util.Set;

/** Detalle de una ejecución: estado, comando, aprobación y hallazgos. */
@Route(value = "app/ejecucion", layout = MainLayout.class)
@PageTitle("Vantix · Ejecución")
@AnonymousAllowed
public class EjecucionView extends VerticalLayout implements BeforeEnterObserver, HasUrlParameter<Long> {

    private static final Set<String> TERMINALES =
            Set.of("TERMINADA", "ERROR", "TIMEOUT", "RECHAZADA");

    private final EjecucionService ejecuciones;

    private Long id;
    private Registration pollReg;

    private final H1 titulo = new H1("Ejecución");
    private final HorizontalLayout estadoBox = new HorizontalLayout();
    private final Paragraph fechas = new Paragraph();
    private final HorizontalLayout acciones = new HorizontalLayout();
    private final Pre comando = new Pre();
    private final Grid<HallazgoDTO> hallazgos = new Grid<>();

    public EjecucionView(EjecucionService ejecuciones) {
        this.ejecuciones = ejecuciones;
        setPadding(true);
        setSpacing(true);

        estadoBox.setAlignItems(Alignment.CENTER);

        comando.getStyle().set("background", "var(--lumo-contrast-5pct)");
        comando.getStyle().set("padding", "1rem");
        comando.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        comando.getStyle().set("overflow-x", "auto");
        comando.getStyle().set("white-space", "pre-wrap");

        hallazgos.setWidthFull();
        hallazgos.addColumn(HallazgoDTO::tipo).setHeader("Tipo").setAutoWidth(true);
        hallazgos.addComponentColumn(h -> UiUtil.severidad(h.severidad())).setHeader("Severidad").setAutoWidth(true);
        hallazgos.addColumn(HallazgoDTO::titulo).setHeader("Título").setAutoWidth(true);
        hallazgos.addColumn(h -> h.detalle() == null ? "" : h.detalle()).setHeader("Detalle");

        add(titulo, estadoBox, fechas, acciones,
                new H2("Comando que se ejecutará"), comando,
                new H2("Hallazgos"), hallazgos);
    }

    @Override
    public void setParameter(BeforeEvent event, Long parameter) {
        this.id = parameter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!UiSesion.activa()) {
            event.rerouteTo(LoginView.class);
            return;
        }
        if (id == null) {
            UiUtil.notificar("Falta el id de la ejecución");
            return;
        }
        pintar();
    }

    private void pintar() {
        try {
            EjecucionDTO e = UiSesion.comoUsuario(() -> ejecuciones.detalle(id));

            titulo.setText(e.codigoAccion() + " · #" + e.id());

            estadoBox.removeAll();
            estadoBox.add(new Span("Estado:"), UiUtil.estado(e.estado()));

            fechas.setText(
                    "Solicitada: " + UiUtil.fecha(e.solicitadaEn())
                            + " | Iniciada: " + UiUtil.fecha(e.iniciadaEn())
                            + " | Terminada: " + UiUtil.fecha(e.terminadaEn())
                            + " | Código: " + (e.codigoSalida() == null ? "-" : e.codigoSalida()));

            comando.setText(e.comandoFinal() == null ? "" : e.comandoFinal());

            acciones.removeAll();
            if ("PENDIENTE".equals(e.estado())) {
                Button aprobar = new Button("Aprobar y ejecutar", ev -> decidir(true));
                aprobar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                Button rechazar = new Button("Rechazar", ev -> decidir(false));
                rechazar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
                acciones.add(aprobar, rechazar);
            }

            boolean terminal = TERMINALES.contains(e.estado());
            hallazgos.setVisible(terminal);
            if (terminal) {
                List<HallazgoDTO> lista = UiSesion.comoUsuario(() -> ejecuciones.hallazgosDe(id));
                hallazgos.setItems(lista);
            }

            UI ui = getUI().orElse(null);
            if (ui != null) {
                ui.setPollInterval("EJECUTANDO".equals(e.estado()) ? 2000 : -1);
            }
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }

    private void decidir(boolean aprobar) {
        try {
            UiSesion.comoUsuario(() -> aprobar ? ejecuciones.aprobar(id) : ejecuciones.rechazar(id));
            pintar();
        } catch (Exception ex) {
            UiUtil.notificar(ex.getMessage());
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (pollReg != null) {
            pollReg.remove();
        }
        pollReg = attachEvent.getUI().addPollListener(e -> {
            if (id != null) {
                pintar();
            }
        });
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        detachEvent.getUI().setPollInterval(-1);
        if (pollReg != null) {
            pollReg.remove();
            pollReg = null;
        }
        super.onDetach(detachEvent);
    }
}
