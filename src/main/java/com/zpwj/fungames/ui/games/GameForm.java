package com.zpwj.fungames.ui.games;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Services.GamesService;
import com.zpwj.fungames.Repository.GenresRepository;
import com.zpwj.fungames.Repository.PlatformsRepository;
import com.vaadin.flow.component.combobox.ComboBox;
import lombok.Setter;

public class GameForm extends FormLayout {
    private final TextField title = new TextField("Tytuł");
    private final TextArea description = new TextArea("Opis");
    private final IntegerField releaseYear = new IntegerField("Rok wydania");
    private final NumberField rating = new NumberField("Ocena (0-10)");
    private final ComboBox<Genres> genre = new ComboBox<>("Gatunek");
    private final ComboBox<Platforms> platform = new ComboBox<>("Platforma");

    private final Button save = new Button("Zapisz", new Icon(VaadinIcon.CHECK));
    private final Button cancel = new Button("Anuluj", new Icon(VaadinIcon.CLOSE_SMALL));

    private final Binder<Games> binder = new Binder<>(Games.class);

    private final GamesService gamesService;
    private final GenresRepository genresRepository;
    private final PlatformsRepository platformsRepository;

    @Setter
    private Runnable onSave;
    @Setter
    private Runnable onCancel;

    public GameForm(GamesService gamesService, GenresRepository genresRepository, PlatformsRepository platformsRepository) {
        this.gamesService = gamesService;
        this.genresRepository = genresRepository;
        this.platformsRepository = platformsRepository;

        // Dane do list
        genre.setItems(genresRepository.findAll());
        genre.setItemLabelGenerator(Genres::getName);
        platform.setItems(platformsRepository.findAll());
        platform.setItemLabelGenerator(Platforms::getName);

        // Pola
        title.setWidthFull();
        description.setWidthFull();
        description.setMinHeight("120px");
        releaseYear.setWidthFull();
        rating.setWidthFull();
        genre.setWidthFull();
        platform.setWidthFull();

        releaseYear.setMin(1970);
        releaseYear.setMax(2100);
        rating.setMin(0.0);
        rating.setMax(10.0);
        rating.setStep(0.1);

        // Walidacja
        binder.forField(title).asRequired("Tytuł wymagany").bind(Games::getTitle, Games::setTitle);
        binder.forField(description).bind(Games::getDescription, Games::setDescription);
        binder.forField(releaseYear).bind(Games::getReleaseYear, Games::setReleaseYear);
        binder.forField(rating).bind(Games::getRating, Games::setRating);
        binder.forField(genre).asRequired("Gatunek wymagany").bind(Games::getGenre, Games::setGenre);
        binder.forField(platform).asRequired("Platforma wymagana").bind(Games::getPlatform, Games::setPlatform);

        // Przyciski
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        save.addClickListener(e -> save());
        cancel.addClickListener(e -> { if (onCancel != null) onCancel.run(); });

        HorizontalLayout buttons = new HorizontalLayout(save, cancel);
        buttons.setWidthFull();
        buttons.setJustifyContentMode(JustifyContentMode.END);

        // Układ formularza: 2 kolumny, auto wąskie na mobilu
        setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("700px", 2)
        );
        add(title, description, releaseYear, rating, genre, platform, buttons);
        setColspan(title, 2);
        setColspan(description, 2);
        setColspan(buttons, 2);
    }

    public void setGame(Games g) {
        binder.setBean(g);
    }

    private void save() {
        Games bean = binder.getBean();
        if (bean == null) return;
        try {
            if (bean.getId() == null) {
                gamesService.create(bean.getTitle(), bean.getDescription(), bean.getReleaseYear(), bean.getRating(), bean.getGenre().getId(), bean.getPlatform().getId());
            } else {
                gamesService.update(bean.getId(), bean.getTitle(), bean.getDescription(), bean.getReleaseYear(), bean.getRating(), bean.getGenre().getId(), bean.getPlatform().getId());
            }
            if (onSave != null) onSave.run();
        } catch (Exception ex) {
            Notification.show("Błąd: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
        }
    }
}
