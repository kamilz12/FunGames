package com.zpwj.fungames.frontend.views.games;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GameRestService;
import com.zpwj.fungames.frontend.service.GenreRestService;
import com.zpwj.fungames.frontend.service.PlatformRestService;
import com.zpwj.fungames.frontend.service.PublisherRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;
import java.util.Map;

@Route(value = "games", layout = MainLayout.class)
public class GamesView extends VerticalLayout implements BeforeEnterObserver {

    private final GameRestService gameService;
    private final GenreRestService genreService;
    private final PlatformRestService platformService;
    private final PublisherRestService publisherService;
    private final Grid<Games> grid;

    private List<Genres> genresList;
    private List<Platforms> platformsList;
    private List<Publisher> publishersList;

    public GamesView(GameRestService gameService, GenreRestService genreService,
                     PlatformRestService platformService, PublisherRestService publisherService) {
        this.gameService = gameService;
        this.genreService = genreService;
        this.platformService = platformService;
        this.publisherService = publisherService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Gry");

        HorizontalLayout toolbar = new HorizontalLayout();
        if (SecurityContextHolder.isAdmin()) {
            Button addButton = new Button("Dodaj grę", e -> openAddDialog());
            addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

            Button exportButton = new Button("Eksportuj gry", e -> exportGames());
            exportButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
            exportButton.getElement().setAttribute("title", "Eksportuj wszystkie gry do JSON");

            toolbar.add(addButton, exportButton);
        }

        TextField searchField = new TextField();
        searchField.setPlaceholder("Szukaj po tytule...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("300px");

        Button searchButton = new Button("Szukaj", e -> {
            String searchText = searchField.getValue();
            if (searchText != null && !searchText.isEmpty()) {
                searchGames(searchText, null, null);
            } else {
                refreshGrid();
            }
        });

        toolbar.add(searchField, searchButton);

        grid = new Grid<>(Games.class, false);
        grid.addColumn(Games::getId).setHeader("ID").setAutoWidth(true);
        grid.addComponentColumn(game -> {
            Button titleButton = new Button(game.getTitle(), e -> {
                getUI().ifPresent(ui -> ui.navigate("games/detail/" + game.getId()));
            });
            titleButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            titleButton.getStyle().set("text-align", "left");
            titleButton.getStyle().set("padding", "0");
            titleButton.getStyle().set("min-width", "auto");
            return titleButton;
        }).setHeader("Tytuł").setAutoWidth(true);
        grid.addColumn(game -> game.getGenre() != null ? game.getGenre().getName() : "").setHeader("Gatunek").setAutoWidth(true);
        grid.addColumn(game -> game.getPlatform() != null ? game.getPlatform().getName() : "").setHeader("Platforma").setAutoWidth(true);
        grid.addColumn(game -> game.getPublisher() != null ? game.getPublisher().getName() : "").setHeader("Wydawca").setAutoWidth(true);
        grid.addColumn(Games::getReleaseYear).setHeader("Rok wydania").setAutoWidth(true);
        grid.addColumn(game -> {
            try {
                Map<String, Object> ratingData = gameService.getGameRating(game.getId());
                Double averageRating = (Double) ratingData.get("averageRating");
                Long reviewsCount = ((Number) ratingData.get("reviewsCount")).longValue();

                if (averageRating != null) {
                    return String.format("%.1f (%d recenzji)", averageRating, reviewsCount);
                } else {
                    return "Brak ocen";
                }
            } catch (Exception e) {
                return "Błąd pobierania oceny";
            }
        }).setHeader("Ocena").setAutoWidth(true);

        grid.addComponentColumn(game -> {
            HorizontalLayout actionsLayout = new HorizontalLayout();

            Button detailsButton = new Button("Szczegóły", e -> {
                getUI().ifPresent(ui -> ui.navigate("games/detail/" + game.getId()));
            });
            detailsButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
            actionsLayout.add(detailsButton);

            if (SecurityContextHolder.isAdmin()) {
                Button editButton = new Button("Edytuj", e -> openEditDialog(game));
                editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

                Button deleteButton = new Button("Usuń", e -> openDeleteDialog(game));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

                actionsLayout.add(editButton, deleteButton);
            }
            Button libraryButton = createLibraryButton(game);
            actionsLayout.add(libraryButton);

            return actionsLayout;
        }).setHeader("Akcje").setAutoWidth(true);

        add(title, toolbar, grid);

        loadReferenceData();
        refreshGrid();
    }

    private void loadReferenceData() {
        if (SecurityContextHolder.isAdmin()) {
            try {
                genresList = genreService.getAll();
            } catch (Exception e) {
                System.err.println("Błąd pobierania gatunków: " + e.getMessage());
                Notification.show("Błąd ładowania gatunków: " + e.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                genresList = List.of();
            }

            try {
                platformsList = platformService.getAll();
            } catch (Exception e) {
                System.err.println("Błąd pobierania platform: " + e.getMessage());
                Notification.show("Błąd ładowania platform: " + e.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                platformsList = List.of();
            }

            try {
                publishersList = publisherService.getAll();
            } catch (Exception e) {
                System.err.println("Błąd pobierania wydawców: " + e.getMessage());
                Notification.show("Błąd ładowania wydawców: " + e.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                publishersList = List.of();
            }
        } else {
            genresList = List.of();
            platformsList = List.of();
            publishersList = List.of();
        }
    }

    private void refreshGrid() {
        try {
            List<Games> games = gameService.getAll();
            grid.setItems(games);
        } catch (Exception e) {
            Notification.show("Błąd pobierania gier: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void searchGames(String title, Long genreId, Long platformId) {
        try {
            List<Games> games = gameService.search(title, genreId, platformId);
            grid.setItems(games);
        } catch (Exception e) {
            Notification.show("Błąd wyszukiwania: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj grę");
        dialog.setWidth("600px");

        TextField titleField = new TextField("Tytuł");
        titleField.setWidthFull();
        titleField.setRequired(true);

        TextArea descriptionField = new TextArea("Opis");
        descriptionField.setWidthFull();

        IntegerField releaseYearField = new IntegerField("Rok wydania");
        releaseYearField.setWidthFull();


        ComboBox<Genres> genreCombo = new ComboBox<>("Gatunek");
        genreCombo.setItems(genresList);
        genreCombo.setItemLabelGenerator(Genres::getName);
        genreCombo.setWidthFull();

        ComboBox<Platforms> platformCombo = new ComboBox<>("Platforma");
        platformCombo.setItems(platformsList);
        platformCombo.setItemLabelGenerator(Platforms::getName);
        platformCombo.setWidthFull();

        ComboBox<Publisher> publisherCombo = new ComboBox<>("Wydawca");
        publisherCombo.setItems(publishersList);
        publisherCombo.setItemLabelGenerator(Publisher::getName);
        publisherCombo.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                Long genreId = genreCombo.getValue() != null ? genreCombo.getValue().getId() : null;
                Long platformId = platformCombo.getValue() != null ? platformCombo.getValue().getId() : null;
                Long publisherId = publisherCombo.getValue() != null ? publisherCombo.getValue().getId() : null;

                gameService.create(
                        titleField.getValue(),
                        descriptionField.getValue(),
                        releaseYearField.getValue(),
                        genreId,
                        platformId,
                        publisherId
                );

                Notification.show("Gra została dodana!")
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

        VerticalLayout formLayout = new VerticalLayout(
                titleField, descriptionField, releaseYearField, genreCombo, platformCombo, publisherCombo
        );
        formLayout.setPadding(false);

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openEditDialog(Games game) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj grę");
        dialog.setWidth("600px");

        TextField titleField = new TextField("Tytuł");
        titleField.setValue(game.getTitle() != null ? game.getTitle() : "");
        titleField.setWidthFull();

        TextArea descriptionField = new TextArea("Opis");
        descriptionField.setValue(game.getDescription() != null ? game.getDescription() : "");
        descriptionField.setWidthFull();

        IntegerField releaseYearField = new IntegerField("Rok wydania");
        releaseYearField.setValue(game.getReleaseYear());
        releaseYearField.setWidthFull();

        String ratingInfo;
        try {
            Map<String, Object> ratingData = gameService.getGameRating(game.getId());
            Double averageRating = (Double) ratingData.get("averageRating");
            Long reviewsCount = ((Number) ratingData.get("reviewsCount")).longValue();

            if (averageRating != null) {
                ratingInfo = String.format("Ocena: %.1f (na podstawie %d recenzji)", averageRating, reviewsCount);
            } else {
                ratingInfo = "Ocena: Brak recenzji";
            }
        } catch (Exception e) {
            ratingInfo = "Ocena: Błąd pobierania danych";
        }
        ratingInfo += " - obliczana automatycznie z recenzji";

        Span ratingLabel = new Span(ratingInfo);
        ratingLabel.getStyle().set("font-style", "italic").set("color", "var(--lumo-secondary-text-color)");

        ComboBox<Genres> genreCombo = new ComboBox<>("Gatunek");
        genreCombo.setItems(genresList);
        genreCombo.setItemLabelGenerator(Genres::getName);
        genreCombo.setValue(game.getGenre());
        genreCombo.setWidthFull();

        ComboBox<Platforms> platformCombo = new ComboBox<>("Platforma");
        platformCombo.setItems(platformsList);
        platformCombo.setItemLabelGenerator(Platforms::getName);
        platformCombo.setValue(game.getPlatform());
        platformCombo.setWidthFull();

        ComboBox<Publisher> publisherCombo = new ComboBox<>("Wydawca");
        publisherCombo.setItems(publishersList);
        publisherCombo.setItemLabelGenerator(Publisher::getName);
        publisherCombo.setValue(game.getPublisher());
        publisherCombo.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                Long genreId = genreCombo.getValue() != null ? genreCombo.getValue().getId() : null;
                Long platformId = platformCombo.getValue() != null ? platformCombo.getValue().getId() : null;

                gameService.update(
                        game.getId(),
                        titleField.getValue(),
                        descriptionField.getValue(),
                        releaseYearField.getValue(),
                        genreId,
                        platformId,
                        publisherCombo.getValue() != null ? publisherCombo.getValue().getId() : null
                );

                Notification.show("Gra została zaktualizowana!")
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

        VerticalLayout formLayout = new VerticalLayout(
                titleField, descriptionField, releaseYearField, ratingLabel, genreCombo, platformCombo
        );
        formLayout.setPadding(false);

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openDeleteDialog(Games game) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń grę");

        dialog.add("Czy na pewno chcesz usunąć grę: " + game.getTitle() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                gameService.delete(game.getId());
                Notification.show("Gra została usunięta!")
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

    private void addToLibrary(Games game) {
        try {
            gameService.addToLibrary(game.getId());
            Notification.show("Gra została dodana do biblioteki!")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        } catch (Exception e) {
            Notification.show("Błąd: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void removeFromLibrary(Games game) {
        try {
            gameService.removeFromLibrary(game.getId());
            Notification.show("Gra została usunięta z biblioteki!")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        } catch (Exception e) {
            Notification.show("Błąd: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private Button createLibraryButton(Games game) {
        try {
            List<Games> myGames = gameService.getMyGames();
            boolean isInLibrary = myGames.stream().anyMatch(g -> g.getId().equals(game.getId()));

            if (isInLibrary) {
                Button removeButton = new Button("Usuń z biblioteki", event -> removeFromLibrary(game));
                removeButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
                return removeButton;
            } else {
                Button addButton = new Button("Dodaj do biblioteki", event -> addToLibrary(game));
                addButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);
                return addButton;
            }
        } catch (Exception ex) {
            Button addButton = new Button("Dodaj do biblioteki", event -> addToLibrary(game));
            addButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);
            return addButton;
        }
    }

    private void exportGames() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Eksportuj gry do JSON");
        dialog.setWidth("600px");

        // ComboBox z predefiniowanymi lokalizacjami
        ComboBox<String> locationCombo = new ComboBox<>("Wybierz lokalizację");
        String userHome = System.getProperty("user.home");
        locationCombo.setItems(
                userHome + "/Downloads",
                userHome + "/Desktop",
                userHome + "/Documents",
                "Własna ścieżka..."
        );
        locationCombo.setValue(userHome + "/Downloads");
        locationCombo.setWidthFull();

        // Pole tekstowe dla własnej ścieżki
        TextField customPathField = new TextField("Własna ścieżka");
        customPathField.setPlaceholder("Wpisz pełną ścieżkę do katalogu");
        customPathField.setWidthFull();
        customPathField.setVisible(false);

        // Pokaż pole tekstowe gdy wybrano "Własna ścieżka..."
        locationCombo.addValueChangeListener(event -> {
            customPathField.setVisible("Własna ścieżka...".equals(event.getValue()));
        });

        Span infoLabel = new Span("Plik zostanie zapisany jako 'games_export.json' w wybranej lokalizacji.");
        infoLabel.getStyle().set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)");

        Button exportButton = new Button("Eksportuj", e -> {
            try {
                String selectedLocation = locationCombo.getValue();
                String finalPath;

                if ("Własna ścieżka...".equals(selectedLocation)) {
                    finalPath = customPathField.getValue();
                    if (finalPath == null || finalPath.trim().isEmpty()) {
                        Notification.show("Proszę podać ścieżkę do katalogu")
                                .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        return;
                    }
                } else {
                    finalPath = selectedLocation;
                }

                // Wywołaj serwis do eksportu
                gameService.exportGames(finalPath);

                String fullPath = finalPath + "/games_export.json";
                Notification.show("Gry zostały pomyślnie wyeksportowane! Plik został zapisany w: " + fullPath)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Błąd podczas eksportu: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        exportButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        VerticalLayout formLayout = new VerticalLayout(locationCombo, customPathField, infoLabel);
        formLayout.setPadding(false);

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, exportButton);
        dialog.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(LoginView.class);
        }
    }
}

