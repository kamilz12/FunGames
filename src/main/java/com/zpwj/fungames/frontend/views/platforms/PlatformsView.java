package com.zpwj.fungames.frontend.views.platforms;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.PlatformRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;

@Route(value = "platforms", layout = MainLayout.class)
public class PlatformsView extends VerticalLayout implements BeforeEnterObserver {

    private final PlatformRestService platformService;
    private final Grid<Platforms> grid;

    public PlatformsView(PlatformRestService platformService) {
        this.platformService = platformService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Platformy");

        Button addButton = new Button("Dodaj platformę", e -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addButton);

        grid = new Grid<>(Platforms.class, false);
        grid.addColumn(Platforms::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Platforms::getName).setHeader("Nazwa").setAutoWidth(true);

        grid.addComponentColumn(platform -> {
            Button editButton = new Button("Edytuj", e -> openEditDialog(platform));
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button deleteButton = new Button("Usuń", e -> openDeleteDialog(platform));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Akcje");

        add(title, toolbar, grid);
        refreshGrid();
    }

    private void refreshGrid() {
        try {
            List<Platforms> platforms = platformService.getAll();
            grid.setItems(platforms);
        } catch (Exception e) {
            Notification.show("Błąd pobierania platform: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj platformę");

        TextField nameField = new TextField("Nazwa");
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                platformService.create(nameField.getValue());
                Notification.show("Platforma została dodana!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                refreshGrid();
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        dialog.add(new VerticalLayout(nameField));
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openEditDialog(Platforms platform) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj platformę");

        TextField nameField = new TextField("Nazwa");
        nameField.setValue(platform.getName());
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                platformService.update(platform.getId(), nameField.getValue());
                Notification.show("Platforma została zaktualizowana!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                refreshGrid();
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        dialog.add(new VerticalLayout(nameField));
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openDeleteDialog(Platforms platform) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń platformę");

        dialog.add("Czy na pewno chcesz usunąć platformę: " + platform.getName() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                platformService.delete(platform.getId());
                Notification.show("Platforma została usunięta!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                refreshGrid();
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        dialog.getFooter().add(cancelButton, confirmButton);
        dialog.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(LoginView.class);
        } else if (!SecurityContextHolder.isAdmin()) {
            event.forwardTo("dashboard");
            Notification.show("Brak uprawnień. Tylko administratorzy mogą zarządzać platformami.")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

