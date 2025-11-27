package com.zpwj.fungames.frontend.views.library;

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
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GameRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;
import java.util.Map;

@Route(value = "library", layout = MainLayout.class)
public class LibraryView extends VerticalLayout implements BeforeEnterObserver {

    private final GameRestService gameService;
    private final Grid<Games> grid;

    public LibraryView(GameRestService gameService) {
        this.gameService = gameService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Moja biblioteka");

        TextField searchField = new TextField();
        searchField.setPlaceholder("Szukaj w bibliotece...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("300px");

        Button refreshButton = new Button("Odśwież", e -> refreshGrid());
        refreshButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(searchField, refreshButton);

        grid = new Grid<>(Games.class, false);
        grid.setSizeFull();

        grid.addColumn(Games::getId).setHeader("ID").setWidth("60px").setFlexGrow(0);

        grid.addComponentColumn(game -> {
            Button titleButton = new Button(game.getTitle(), e -> {
                getUI().ifPresent(ui -> ui.navigate("games/detail/" + game.getId()));
            });
            titleButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            titleButton.getStyle().set("text-align", "left");
            titleButton.getStyle().set("padding", "0");
            titleButton.getStyle().set("min-width", "auto");
            titleButton.getStyle().set("white-space", "normal");
            titleButton.getStyle().set("word-break", "break-word");
            return titleButton;
        }).setHeader("Tytuł").setFlexGrow(3);

        grid.addColumn(game -> game.getGenre() != null ? game.getGenre().getName() : "")
                .setHeader("Gatunek").setWidth("120px").setFlexGrow(1);

        grid.addColumn(game -> game.getPlatform() != null ? game.getPlatform().getName() : "")
                .setHeader("Platforma").setWidth("120px").setFlexGrow(1);

        grid.addColumn(game -> game.getPublisher() != null ? game.getPublisher().getName() : "")
                .setHeader("Wydawca").setWidth("120px").setFlexGrow(1);

        grid.addColumn(Games::getReleaseYear).setHeader("Rok").setWidth("80px").setFlexGrow(0);

        grid.addColumn(game -> {
            try {
                Map<String, Object> ratingData = gameService.getGameRating(game.getId());
                Double averageRating = (Double) ratingData.get("averageRating");
                Long reviewsCount = ((Number) ratingData.get("reviewsCount")).longValue();

                if (averageRating != null) {
                    return String.format("%.1f (%d)", averageRating, reviewsCount);
                } else {
                    return "Brak ocen";
                }
            } catch (Exception e) {
                return "Błąd";
            }
        }).setHeader("Ocena").setWidth("100px").setFlexGrow(0);

        grid.addComponentColumn(game -> {
            HorizontalLayout actionsLayout = new HorizontalLayout();
            actionsLayout.setSpacing(false);
            actionsLayout.setPadding(false);

            Button detailsButton = new Button("Szczegóły", e -> {
                getUI().ifPresent(ui -> ui.navigate("games/detail/" + game.getId()));
            });
            detailsButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);

            Button removeButton = new Button("Usuń", e -> openRemoveDialog(game));
            removeButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

            actionsLayout.add(detailsButton, removeButton);
            return actionsLayout;
        }).setHeader("Akcje").setWidth("160px").setFlexGrow(0);

        searchField.addValueChangeListener(e -> {
            String filter = e.getValue().toLowerCase();
            if (filter.isEmpty()) {
                refreshGrid();
            } else {
                try {
                    List<Games> allGames = gameService.getMyGames();
                    List<Games> filtered = allGames.stream()
                            .filter(game -> game.getTitle().toLowerCase().contains(filter))
                            .toList();
                    grid.setItems(filtered);
                } catch (Exception ex) {
                    Notification.show("Błąd filtrowania: " + ex.getMessage())
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            }
        });

        add(title, toolbar, grid);
        refreshGrid();
    }

    private void refreshGrid() {
        try {
            List<Games> myGames = gameService.getMyGames();
            grid.setItems(myGames);
            if (myGames.isEmpty()) {
                Notification.show("Twoja biblioteka jest pusta. Dodaj gry z widoku 'Gry'!")
                        .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            }
        } catch (Exception e) {
            Notification.show("Błąd pobierania biblioteki: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openRemoveDialog(Games game) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń z biblioteki");

        dialog.add("Czy na pewno chcesz usunąć grę '" + game.getTitle() + "' z biblioteki?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                gameService.removeFromLibrary(game.getId());
                Notification.show("Gra została usunięta z biblioteki!")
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
        }
    }
}
