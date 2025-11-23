package com.zpwj.fungames.frontend.views.games;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GameRestService;
import com.zpwj.fungames.frontend.service.GenreRestService;
import com.zpwj.fungames.frontend.service.PlatformRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;

@Route(value = "games", layout = MainLayout.class)
public class GamesView extends VerticalLayout implements BeforeEnterObserver {

    private final GameRestService gameService;
    private final GenreRestService genreService;
    private final PlatformRestService platformService;
    private final Grid<Games> grid;

    private List<Genres> genresList;
    private List<Platforms> platformsList;

    public GamesView(GameRestService gameService, GenreRestService genreService,
                     PlatformRestService platformService) {
        this.gameService = gameService;
        this.genreService = genreService;
        this.platformService = platformService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Gry");

        // Toolbar z przyciskiem dodawania i filtrem
        HorizontalLayout toolbar = new HorizontalLayout();

        // Przycisk dodawania tylko dla administratorów
        if (SecurityContextHolder.isAdmin()) {
            Button addButton = new Button("Dodaj grę", e -> openAddDialog());
            addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            toolbar.add(addButton);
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

        // Grid
        grid = new Grid<>(Games.class, false);
        grid.addColumn(Games::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Games::getTitle).setHeader("Tytuł").setAutoWidth(true);
        grid.addColumn(game -> game.getGenre() != null ? game.getGenre().getName() : "").setHeader("Gatunek").setAutoWidth(true);
        grid.addColumn(game -> game.getPlatform() != null ? game.getPlatform().getName() : "").setHeader("Platforma").setAutoWidth(true);
        grid.addColumn(Games::getReleaseYear).setHeader("Rok wydania").setAutoWidth(true);
        grid.addColumn(Games::getRating).setHeader("Ocena").setAutoWidth(true);

        grid.addComponentColumn(game -> {
            HorizontalLayout actionsLayout = new HorizontalLayout();

            // Przyciski administracyjne tylko dla administratorów
            if (SecurityContextHolder.isAdmin()) {
                Button editButton = new Button("Edytuj", e -> openEditDialog(game));
                editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

                Button deleteButton = new Button("Usuń", e -> openDeleteDialog(game));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

                actionsLayout.add(editButton, deleteButton);
            }

            // Przycisk dodawania do biblioteki dla wszystkich zalogowanych użytkowników
            Button addToLibraryButton = new Button("Dodaj do biblioteki", e -> addToLibrary(game));
            addToLibraryButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);
            actionsLayout.add(addToLibraryButton);

            return actionsLayout;
        }).setHeader("Akcje").setAutoWidth(true);

        add(title, toolbar, grid);

        loadReferenceData();
        refreshGrid();
    }

    private void loadReferenceData() {
        try {
            genresList = genreService.getAll();
        } catch (Exception e) {
            System.err.println("Błąd pobierania gatunków: " + e.getMessage());
            e.printStackTrace();
            Notification.show("Błąd ładowania gatunków: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            genresList = List.of(); // Ustawienie pustej listy aby uniknąć NullPointerException
        }

        try {
            platformsList = platformService.getAll();
        } catch (Exception e) {
            System.err.println("Błąd pobierania platform: " + e.getMessage());
            e.printStackTrace();
            Notification.show("Błąd ładowania platform: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            platformsList = List.of(); // Ustawienie pustej listy aby uniknąć NullPointerException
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

        NumberField ratingField = new NumberField("Ocena");
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();

        ComboBox<Genres> genreCombo = new ComboBox<>("Gatunek");
        genreCombo.setItems(genresList);
        genreCombo.setItemLabelGenerator(Genres::getName);
        genreCombo.setWidthFull();

        ComboBox<Platforms> platformCombo = new ComboBox<>("Platforma");
        platformCombo.setItems(platformsList);
        platformCombo.setItemLabelGenerator(Platforms::getName);
        platformCombo.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                Long genreId = genreCombo.getValue() != null ? genreCombo.getValue().getId() : null;
                Long platformId = platformCombo.getValue() != null ? platformCombo.getValue().getId() : null;

                gameService.create(
                    titleField.getValue(),
                    descriptionField.getValue(),
                    releaseYearField.getValue(),
                    ratingField.getValue(),
                    genreId,
                    platformId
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
            titleField, descriptionField, releaseYearField, ratingField, genreCombo, platformCombo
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

        NumberField ratingField = new NumberField("Ocena");
        ratingField.setValue(game.getRating());
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();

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

        Button saveButton = new Button("Zapisz", e -> {
            try {
                Long genreId = genreCombo.getValue() != null ? genreCombo.getValue().getId() : null;
                Long platformId = platformCombo.getValue() != null ? platformCombo.getValue().getId() : null;

                gameService.update(
                    game.getId(),
                    titleField.getValue(),
                    descriptionField.getValue(),
                    releaseYearField.getValue(),
                    ratingField.getValue(),
                    genreId,
                    platformId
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
            titleField, descriptionField, releaseYearField, ratingField, genreCombo, platformCombo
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
        } catch (Exception e) {
            Notification.show("Błąd: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(LoginView.class);
        }
    }
}

