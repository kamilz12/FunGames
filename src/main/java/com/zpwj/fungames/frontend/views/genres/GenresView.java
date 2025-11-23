package com.zpwj.fungames.frontend.views.genres;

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
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GenreRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;

@Route(value = "genres", layout = MainLayout.class)
public class GenresView extends VerticalLayout implements BeforeEnterObserver {

    private final GenreRestService genreService;
    private final Grid<Genres> grid;

    public GenresView(GenreRestService genreService) {
        this.genreService = genreService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Gatunki");

        Button addButton = new Button("Dodaj gatunek", e -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button importButton = new Button("Importuj z JSON", e -> openImportDialog());
        importButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        importButton.getElement().setAttribute("title", "Importuj gatunki z pliku JSON");

        HorizontalLayout toolbar = new HorizontalLayout(addButton, importButton);

        grid = new Grid<>(Genres.class, false);
        grid.addColumn(Genres::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Genres::getName).setHeader("Nazwa").setAutoWidth(true);

        grid.addComponentColumn(genre -> {
            Button editButton = new Button("Edytuj", e -> openEditDialog(genre));
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

            Button deleteButton = new Button("Usuń", e -> openDeleteDialog(genre));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Akcje");

        add(title, toolbar, grid);
        refreshGrid();
    }

    private void refreshGrid() {
        try {
            List<Genres> genres = genreService.getAll();
            grid.setItems(genres);
        } catch (Exception e) {
            Notification.show("Błąd pobierania gatunków: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj gatunek");

        TextField nameField = new TextField("Nazwa");
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                genreService.create(nameField.getValue());
                Notification.show("Gatunek został dodany!")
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

    private void openEditDialog(Genres genre) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj gatunek");

        TextField nameField = new TextField("Nazwa");
        nameField.setValue(genre.getName());
        nameField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                genreService.update(genre.getId(), nameField.getValue());
                Notification.show("Gatunek został zaktualizowany!")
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

    private void openDeleteDialog(Genres genre) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń gatunek");

        dialog.add("Czy na pewno chcesz usunąć gatunek: " + genre.getName() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                genreService.delete(genre.getId());
                Notification.show("Gatunek został usunięty!")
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

    private void openImportDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Importuj gatunki z pliku JSON");
        dialog.setWidth("600px");

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("application/json", ".json");
        upload.setMaxFiles(1);
        upload.setDropLabel(new com.vaadin.flow.component.html.Span("Przeciągnij plik JSON tutaj..."));

        com.vaadin.flow.component.html.Div uploadInfo = new com.vaadin.flow.component.html.Div();
        uploadInfo.getStyle().set("color", "var(--lumo-secondary-text-color)");
        uploadInfo.getStyle().set("font-size", "0.8rem");
        uploadInfo.setText("Format pliku: [{\"name\": \"Akcja\"}, {\"name\": \"RPG\"}, ...]");

        Button importButton = new Button("Importuj");
        importButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        importButton.setEnabled(false);

        upload.addSucceededListener(event -> {
            importButton.setEnabled(true);
            Notification.show("Plik został wczytany: " + event.getFileName())
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        upload.addFailedListener(event -> {
            importButton.setEnabled(false);
            Notification.show("Błąd podczas wczytywania pliku: " + event.getReason().getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        });

        importButton.addClickListener(e -> {
            try {
                if (buffer.getInputStream() != null) {
                    genreService.importGenresFromFile(buffer.getInputStream(), buffer.getFileName());

                    Notification.show("Gatunki zostały pomyślnie zaimportowane!")
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    dialog.close();
                    refreshGrid();
                } else {
                    Notification.show("Proszę wybrać plik do importu!")
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            } catch (Exception ex) {
                Notification.show("Błąd podczas importu: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        VerticalLayout layout = new VerticalLayout(upload, uploadInfo);
        layout.setPadding(false);

        dialog.add(layout);
        dialog.getFooter().add(cancelButton, importButton);
        dialog.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(LoginView.class);
        } else if (!SecurityContextHolder.isAdmin()) {
            event.forwardTo("dashboard");
        }
    }
}
