package com.zpwj.fungames.frontend.views.publishers;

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
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.PublisherRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;

@Route(value = "publishers", layout = MainLayout.class)
public class PublishersView extends VerticalLayout implements BeforeEnterObserver {

    private final PublisherRestService publisherService;
    private final Grid<Publisher> grid;

    public PublishersView(PublisherRestService publisherService) {
        this.publisherService = publisherService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Wydawcy");

        Button addButton = new Button("Dodaj wydawcę", e -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addButton);

        grid = new Grid<>(Publisher.class, false);
        grid.addColumn(Publisher::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Publisher::getName).setHeader("Nazwa").setAutoWidth(true);

        grid.addComponentColumn(publisher -> {
            Button editButton = new Button("Edytuj", e -> openEditDialog(publisher));
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button deleteButton = new Button("Usuń", e -> openDeleteDialog(publisher));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Akcje");

        add(title, toolbar, grid);
        refreshGrid();
    }

    private void refreshGrid() {
        try {
            List<Publisher> publishers = publisherService.getAll();
            grid.setItems(publishers);
        } catch (Exception e) {
            Notification.show("Błąd pobierania wydawców: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj wydawcę");

        TextField nameField = new TextField("Nazwa");
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                publisherService.create(nameField.getValue());
                Notification.show("Wydawca został dodany!")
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

    private void openEditDialog(Publisher publisher) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj wydawcę");

        TextField nameField = new TextField("Nazwa");
        nameField.setValue(publisher.getName());
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                publisherService.update(publisher.getId(), nameField.getValue());
                Notification.show("Wydawca został zaktualizowany!")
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

    private void openDeleteDialog(Publisher publisher) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń wydawcę");

        dialog.add("Czy na pewno chcesz usunąć wydawcę: " + publisher.getName() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                publisherService.delete(publisher.getId());
                Notification.show("Wydawca został usunięty!")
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
            Notification.show("Brak uprawnień. Tylko administratorzy mogą zarządzać wydawcami.")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

