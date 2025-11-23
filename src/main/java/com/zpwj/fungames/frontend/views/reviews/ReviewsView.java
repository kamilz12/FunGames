package com.zpwj.fungames.frontend.views.reviews;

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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GameRestService;
import com.zpwj.fungames.frontend.service.ReviewRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;

@Route(value = "reviews", layout = MainLayout.class)
public class ReviewsView extends VerticalLayout implements BeforeEnterObserver {

    private final ReviewRestService reviewService;
    private final GameRestService gameService;
    private final Grid<Review> grid;

    public ReviewsView(ReviewRestService reviewService, GameRestService gameService) {
        this.reviewService = reviewService;
        this.gameService = gameService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("Recenzje");

        Button addButton = new Button("Dodaj recenzję", e -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addButton);

        grid = new Grid<>(Review.class, false);
        grid.addColumn(Review::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Review::getName).setHeader("Nazwa").setAutoWidth(true);
        grid.addColumn(Review::getRating).setHeader("Ocena").setAutoWidth(true);
        grid.addColumn(review -> review.getUser() != null ? review.getUser().getUsername() : "")
                .setHeader("Użytkownik").setAutoWidth(true);

        grid.addComponentColumn(review -> {
            HorizontalLayout actionsLayout = new HorizontalLayout();

            // Sprawdź czy użytkownik może edytować recenzję (własna recenzja lub administrator)
            String currentUsername = SecurityContextHolder.getUsername();
            boolean canEdit = SecurityContextHolder.isAdmin() ||
                             (review.getUser() != null && review.getUser().getUsername().equals(currentUsername));

            if (canEdit) {
                Button editButton = new Button("Edytuj", e -> openEditDialog(review));
                editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);

                Button deleteButton = new Button("Usuń", e -> openDeleteDialog(review));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

                actionsLayout.add(editButton, deleteButton);
            }

            return actionsLayout;
        }).setHeader("Akcje");

        add(title, toolbar, grid);
        refreshGrid();
    }

    private void refreshGrid() {
        try {
            List<Review> reviews = reviewService.getAll();
            grid.setItems(reviews);
        } catch (Exception e) {
            Notification.show("Błąd pobierania recenzji: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj recenzję");
        dialog.setWidth("500px");

        ComboBox<Games> gameComboBox = new ComboBox<>("Gra");
        gameComboBox.setItemLabelGenerator(Games::getTitle);
        gameComboBox.setWidthFull();
        gameComboBox.setRequired(true);

        // Załaduj gry
        try {
            List<Games> games = gameService.getAll();
            gameComboBox.setItems(games);
        } catch (Exception e) {
            Notification.show("Błąd pobierania gier: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }

        TextField nameField = new TextField("Nazwa recenzji");
        nameField.setWidthFull();
        nameField.setRequired(true);

        TextArea contentField = new TextArea("Treść recenzji");
        contentField.setWidthFull();
        contentField.setRequired(true);

        NumberField ratingField = new NumberField("Ocena");
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();
        ratingField.setRequired(true);

        Button saveButton = new Button("Zapisz", e -> {
            if (gameComboBox.isEmpty() || nameField.isEmpty() || contentField.isEmpty() || ratingField.isEmpty()) {
                Notification.show("Wypełnij wszystkie wymagane pola")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                reviewService.createReviewForGame(
                    gameComboBox.getValue().getId(),
                    nameField.getValue(),
                    contentField.getValue(),
                    ratingField.getValue().floatValue()
                );

                Notification.show("Recenzja została dodana!")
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

        VerticalLayout formLayout = new VerticalLayout(gameComboBox, nameField, contentField, ratingField);
        formLayout.setPadding(false);

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openEditDialog(Review review) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj recenzję");
        dialog.setWidth("500px");

        TextField nameField = new TextField("Nazwa recenzji");
        nameField.setValue(review.getName() != null ? review.getName() : "");
        nameField.setWidthFull();

        TextArea contentField = new TextArea("Treść recenzji");
        contentField.setValue(review.getContent() != null ? review.getContent() : "");
        contentField.setWidthFull();

        NumberField ratingField = new NumberField("Ocena");
        ratingField.setValue((double) review.getRating());
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();

        Button saveButton = new Button("Zapisz", e -> {
            try {
                reviewService.update(
                    review.getId(),
                    nameField.getValue(),
                    contentField.getValue(),
                    ratingField.getValue().floatValue()
                );

                Notification.show("Recenzja została zaktualizowana!")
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

        VerticalLayout formLayout = new VerticalLayout(nameField, contentField, ratingField);
        formLayout.setPadding(false);

        dialog.add(formLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }

    private void openDeleteDialog(Review review) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń recenzję");

        dialog.add("Czy na pewno chcesz usunąć recenzję: " + review.getName() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                reviewService.delete(review.getId());
                Notification.show("Recenzja została usunięta!")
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


