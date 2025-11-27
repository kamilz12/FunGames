package com.zpwj.fungames.frontend.views.games;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.GameRestService;
import com.zpwj.fungames.frontend.service.ReviewRestService;
import com.zpwj.fungames.frontend.views.MainLayout;
import com.zpwj.fungames.frontend.views.auth.LoginView;

import java.util.List;
import java.util.Map;

@Route(value = "games/detail/:gameId?", layout = MainLayout.class)
public class GameDetailView extends VerticalLayout implements BeforeEnterObserver, HasUrlParameter<Long> {

    private final GameRestService gameService;
    private final ReviewRestService reviewService;

    private Long gameId;
    private Games game;
    private boolean isInLibrary = false;

    private H2 gameTitle;
    private Paragraph gameDescription;
    private Span gameDetails;
    private Button actionButton;
    private Button reviewButton;
    private Grid<Review> reviewsGrid;

    public GameDetailView(GameRestService gameService, ReviewRestService reviewService) {
        this.gameService = gameService;
        this.reviewService = reviewService;

        setSizeFull();
        setPadding(true);

        createLayout();
    }

    private void createLayout() {
        addClassName("game-detail-container");
        setSizeFull();
        setPadding(true);
        getStyle().set("max-width", "100%");
        getStyle().set("box-sizing", "border-box");

        gameTitle = new H2();
        gameTitle.addClassName("game-title");
        gameTitle.getStyle().set("word-wrap", "break-word");
        gameTitle.getStyle().set("margin", "0 0 var(--lumo-space-s) 0");

        gameDescription = new Paragraph();
        gameDescription.getStyle().set("word-wrap", "break-word");

        gameDetails = new Span();
        gameDetails.addClassName("game-details");
        gameDetails.getStyle().set("color", "var(--lumo-secondary-text-color)");
        gameDetails.getStyle().set("font-size", "0.9rem");
        gameDetails.getStyle().set("line-height", "1.4");
        gameDetails.getStyle().set("word-wrap", "break-word");

        actionButton = new Button();
        actionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        actionButton.getStyle().set("margin", "4px");

        reviewButton = new Button("Dodaj recenzję");
        reviewButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        reviewButton.addClickListener(e -> openReviewDialog());
        reviewButton.setVisible(false);
        reviewButton.getStyle().set("margin", "4px");

        HorizontalLayout buttonsLayout = new HorizontalLayout(actionButton, reviewButton);
        buttonsLayout.setSpacing(true);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(HorizontalLayout.JustifyContentMode.START);
        buttonsLayout.getStyle().set("gap", "var(--lumo-space-s)");
        buttonsLayout.getStyle().set("flex-wrap", "wrap");
        buttonsLayout.getStyle().set("align-items", "flex-start");

        VerticalLayout gameInfo = new VerticalLayout(gameTitle, gameDetails, gameDescription, buttonsLayout);
        gameInfo.addClassName("game-info-section");
        gameInfo.setPadding(true);
        gameInfo.setSpacing(true);
        gameInfo.getStyle().set("background", "var(--lumo-contrast-5pct)");
        gameInfo.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        gameInfo.getStyle().set("margin-bottom", "var(--lumo-space-l)");

        H3 reviewsTitle = new H3("Recenzje użytkowników");
        reviewsTitle.addClassName("reviews-section");

        reviewsGrid = new Grid<>(Review.class, false);
        reviewsGrid.setWidthFull();
        reviewsGrid.setMinHeight("300px");
        reviewsGrid.setMaxHeight("600px");
        reviewsGrid.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        reviewsGrid.getStyle().set("overflow-x", "auto");

        reviewsGrid.getStyle().set("height", "auto");

        reviewsGrid.addColumn(Review::getName)
                .setHeader("Tytuł")
                .setAutoWidth(true)
                .setFlexGrow(2)
                .setResizable(true);

        reviewsGrid.addColumn(review -> {
                    String content = review.getContent();
                    if (content != null && content.length() > 100) {
                        return content.substring(0, 97) + "...";
                    }
                    return content;
                })
                .setHeader("Treść")
                .setAutoWidth(false)
                .setWidth("250px")
                .setFlexGrow(4)
                .setResizable(true);

        reviewsGrid.addColumn(Review::getRating)
                .setHeader("Ocena")
                .setAutoWidth(true)
                .setWidth("70px")
                .setFlexGrow(0)
                .setResizable(false);

        reviewsGrid.addColumn(review -> review.getUser() != null ? review.getUser().getUsername() : "")
                .setHeader("Autor")
                .setAutoWidth(true)
                .setWidth("100px")
                .setFlexGrow(1)
                .setResizable(true);

        reviewsGrid.addComponentColumn(review -> {
            VerticalLayout actions = new VerticalLayout();
            actions.setPadding(false);
            actions.setSpacing(false);
            actions.getStyle().set("gap", "2px");

            String currentUsername = SecurityContextHolder.getUsername();
            boolean isAdmin = SecurityContextHolder.isAdmin();
            boolean canEdit = isAdmin || (review.getUser() != null && currentUsername != null &&
                    currentUsername.equals(review.getUser().getUsername()));

            if (canEdit) {
                Button editButton = new Button("✎", e -> openEditReviewDialog(review));
                editButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
                editButton.setWidthFull();
                editButton.setTooltipText(isAdmin && !currentUsername.equals(review.getUser().getUsername()) ?
                        "Edytuj recenzję (jako administrator)" : "Edytuj recenzję");
                editButton.getStyle().set("min-width", "auto");
                editButton.getStyle().set("padding", "4px 8px");
                editButton.getStyle().set("font-size", "14px");

                Button deleteButton = new Button("✕", e -> openDeleteReviewDialog(review));
                deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                deleteButton.setWidthFull();
                deleteButton.setTooltipText(isAdmin && !currentUsername.equals(review.getUser().getUsername()) ?
                        "Usuń recenzję (jako administrator)" : "Usuń recenzję");
                deleteButton.getStyle().set("min-width", "auto");
                deleteButton.getStyle().set("padding", "4px 8px");
                deleteButton.getStyle().set("font-size", "14px");

                actions.add(editButton, deleteButton);
            }

            return actions;
        }).setHeader("Akcje").setAutoWidth(true).setFlexGrow(0).setWidth("70px");

        reviewsGrid.setMultiSort(false);
        reviewsGrid.setColumnReorderingAllowed(false);
        reviewsGrid.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        reviewsGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);

        reviewsGrid.getStyle().set("overflow-x", "auto");
        reviewsGrid.getStyle().set("min-width", "100%");

        add(gameInfo, reviewsTitle, reviewsGrid);

        getStyle().set("max-width", "100%");
        getStyle().set("padding", "var(--lumo-space-m)");
        getStyle().set("box-sizing", "border-box");
    }

    @Override
    public void setParameter(BeforeEvent event, Long gameId) {
        this.gameId = gameId;
        loadGameData();
    }

    private void loadGameData() {
        if (gameId == null) {
            return;
        }

        try {
            game = gameService.getById(gameId);

            try {
                List<Games> myGames = gameService.getMyGames();
                isInLibrary = myGames.stream().anyMatch(g -> g.getId().equals(gameId));
            } catch (Exception e) {
                isInLibrary = false;
            }

            updateGameDisplay();
            loadReviews();

        } catch (Exception e) {
            Notification.show("Błąd ładowania gry: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void updateGameDisplay() {
        gameTitle.setText(game.getTitle());

        StringBuilder details = new StringBuilder();
        if (game.getGenre() != null) {
            details.append("Gatunek: ").append(game.getGenre().getName()).append(" | ");
        }
        if (game.getPlatform() != null) {
            details.append("Platforma: ").append(game.getPlatform().getName()).append(" | ");
        }
        if (game.getPublisher() != null) {
            details.append("Wydawca: ").append(game.getPublisher().getName()).append(" | ");
        }
        if (game.getReleaseYear() != null) {
            details.append("Rok: ").append(game.getReleaseYear()).append(" | ");
        }

        try {
            Map<String, Object> ratingData = gameService.getGameRating(game.getId());
            Double averageRating = (Double) ratingData.get("averageRating");
            Long reviewsCount = ((Number) ratingData.get("reviewsCount")).longValue();

            if (averageRating != null) {
                details.append(String.format("Ocena: %.1f (na podstawie %d recenzji)", averageRating, reviewsCount));
            } else {
                details.append("Ocena: Brak recenzji");
            }
        } catch (Exception e) {
            details.append("Ocena: Błąd pobierania");
        }

        gameDetails.setText(details.toString());

        gameDescription.setText(game.getDescription() != null ? game.getDescription() : "Brak opisu");

        if (isInLibrary) {
            actionButton.setText("W bibliotece");
            actionButton.setEnabled(false);
            actionButton.removeThemeVariants(ButtonVariant.LUMO_PRIMARY);
            actionButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

            checkUserReview();
        } else {
            actionButton.setText("Dodaj do biblioteki");
            actionButton.setEnabled(true);
            actionButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            actionButton.addClickListener(e -> addToLibrary());
            reviewButton.setVisible(false);
        }
    }

    private void checkUserReview() {
        try {
            List<Review> myReviews = reviewService.getMyReviews();
            boolean hasReview = myReviews.stream()
                    .anyMatch(review -> review.getGame() != null && review.getGame().getId().equals(gameId));

            reviewButton.setVisible(!hasReview);
            if (hasReview) {
                reviewButton.setText("Recenzja już dodana");
                reviewButton.setEnabled(false);
            }
        } catch (Exception e) {
            reviewButton.setVisible(true);
        }
    }

    private void addToLibrary() {
        try {
            gameService.addToLibrary(gameId);
            Notification.show("Gra została dodana do biblioteki!")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            isInLibrary = true;
            updateGameDisplay();
        } catch (Exception e) {
            Notification.show("Błąd dodawania do biblioteki: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void loadReviews() {
        try {
            List<Review> reviews = reviewService.getReviewsForGame(gameId);
            reviewsGrid.setItems(reviews);

            if (reviews.isEmpty()) {
                reviewsGrid.setHeight("100px");
                Notification.show("Brak recenzji dla tej gry")
                        .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
            } else {
                int rowHeight = 50;
                int headerHeight = 40;
                int calculatedHeight = Math.min(Math.max(reviews.size() * rowHeight + headerHeight, 200), 600);
                reviewsGrid.setHeight(calculatedHeight + "px");
            }
        } catch (Exception e) {
            reviewsGrid.setHeight("100px");
            Notification.show("Błąd ładowania recenzji: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void openReviewDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dodaj recenzję dla: " + game.getTitle());
        dialog.setWidth("600px");

        TextField nameField = new TextField("Tytuł recenzji");
        nameField.setWidthFull();
        nameField.setRequired(true);

        TextArea contentField = new TextArea("Treść recenzji");
        contentField.setWidthFull();
        contentField.setRequired(true);
        contentField.setHeight("150px");

        NumberField ratingField = new NumberField("Ocena (0-10)");
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();
        ratingField.setRequired(true);

        Button saveButton = new Button("Dodaj recenzję", e -> {
            String name = nameField.getValue();
            String content = contentField.getValue();
            Double ratingValue = ratingField.getValue();

            if (name == null || name.trim().isEmpty()) {
                Notification.show("Tytuł recenzji jest wymagany!")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            if (content == null || content.trim().isEmpty()) {
                Notification.show("Treść recenzji jest wymagana!")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            if (ratingValue == null || ratingValue < 0 || ratingValue > 10) {
                Notification.show("Ocena musi być w zakresie 0-10!")
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }

            try {
                reviewService.createReviewForGame(gameId, name.trim(), content.trim(), ratingValue.floatValue());
                Notification.show("Recenzja została dodana!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadReviews();
                checkUserReview();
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

    private void openEditReviewDialog(Review review) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj recenzję");
        dialog.setWidth("600px");

        TextField nameField = new TextField("Tytuł recenzji");
        nameField.setValue(review.getName());
        nameField.setWidthFull();
        nameField.setRequired(true);

        TextArea contentField = new TextArea("Treść recenzji");
        contentField.setValue(review.getContent());
        contentField.setWidthFull();
        contentField.setRequired(true);
        contentField.setHeight("150px");

        NumberField ratingField = new NumberField("Ocena (0-10)");
        ratingField.setValue((double) review.getRating());
        ratingField.setMin(0);
        ratingField.setMax(10);
        ratingField.setStep(0.1);
        ratingField.setWidthFull();
        ratingField.setRequired(true);

        Button saveButton = new Button("Zapisz", e -> {
            try {
                reviewService.update(review.getId(), nameField.getValue().trim(),
                        contentField.getValue().trim(), ratingField.getValue().floatValue());
                Notification.show("Recenzja została zaktualizowana!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadReviews();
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

    private void openDeleteReviewDialog(Review review) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Usuń recenzję");

        dialog.add("Czy na pewno chcesz usunąć recenzję: " + review.getName() + "?");

        Button confirmButton = new Button("Usuń", e -> {
            try {
                reviewService.delete(review.getId());
                Notification.show("Recenzja została usunięta!")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                loadReviews();
                checkUserReview();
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

