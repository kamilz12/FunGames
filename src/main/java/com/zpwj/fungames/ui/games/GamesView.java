package com.zpwj.fungames.ui.games;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Repository.GenresRepository;
import com.zpwj.fungames.Repository.PlatformsRepository;
import com.zpwj.fungames.Services.GamesService;
import com.zpwj.fungames.ui.MainLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import jakarta.annotation.security.PermitAll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@PageTitle("Gry")
@Route(value = "games", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@PermitAll
public class GamesView extends VerticalLayout {

    private final GamesService gamesService;
    private final GenresRepository genresRepository;
    private final PlatformsRepository platformsRepository;

    private final Grid<Games> grid = new Grid<>(Games.class, false);
    private final TextField filterTitle = new TextField("Tytuł zawiera");
    private final ComboBox<Genres> filterGenre = new ComboBox<>("Gatunek");
    private final ComboBox<Platforms> filterPlatform = new ComboBox<>("Platforma");
    private final IntegerField minYear = new IntegerField("Rok od");
    private final IntegerField maxYear = new IntegerField("Rok do");
    private final NumberField minRating = new NumberField("Ocena min");
    private final NumberField maxRating = new NumberField("Ocena max");

    private final Button search = new Button("Szukaj", new Icon(VaadinIcon.SEARCH));
    private final Button clear = new Button("Wyczyść", new Icon(VaadinIcon.ERASER));
    private final Button addGame = new Button("Dodaj grę", new Icon(VaadinIcon.PLUS_CIRCLE_O));

    private final GameForm form;

    public GamesView(GamesService gamesService, GenresRepository genresRepository, PlatformsRepository platformsRepository) {
        this.gamesService = gamesService;
        this.genresRepository = genresRepository;
        this.platformsRepository = platformsRepository;
        this.form = new GameForm(gamesService, genresRepository, platformsRepository);

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        configureGrid();
        configureFilters();
        configureForm();

        // Pasek filtrów i akcji
        HorizontalLayout toolbar = new HorizontalLayout(filterTitle, filterGenre, filterPlatform, minYear, maxYear, minRating, maxRating, search, clear, addGame);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setSpacing(true);
        toolbar.getStyle().set("flex-wrap", "wrap"); // responsywne zawijanie zamiast setWrapMode
        toolbar.getStyle().set("background", "var(--lumo-contrast-5pct)");
        toolbar.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        toolbar.getStyle().set("padding", "var(--lumo-space-s)");

        // Opakowanie formularza w "kartę" i wyśrodkowanie
        HorizontalLayout formWrapper = new HorizontalLayout(form);
        formWrapper.setWidthFull();
        formWrapper.setJustifyContentMode(JustifyContentMode.CENTER);
        formWrapper.setPadding(false);

        add(toolbar, grid, formWrapper);

        updateList();
    }

    private void configureGrid() {
        grid.addColumn(Games::getTitle).setHeader("Tytuł").setAutoWidth(true).setSortable(true).setResizable(true);
        grid.addColumn(g -> g.getGenre() != null ? g.getGenre().getName() : "-").setHeader("Gatunek").setAutoWidth(true).setResizable(true);
        grid.addColumn(g -> g.getPlatform() != null ? g.getPlatform().getName() : "-").setHeader("Platforma").setAutoWidth(true).setResizable(true);
        grid.addColumn(Games::getReleaseYear).setHeader("Rok").setAutoWidth(true).setResizable(true);
        grid.addColumn(Games::getRating).setHeader("Ocena").setAutoWidth(true).setResizable(true);
        grid.addColumn(Games::getDescription).setHeader("Opis").setFlexGrow(1);
        grid.setHeight("60vh");
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);

        grid.asSingleSelect().addValueChangeListener(e -> editGame(e.getValue()));
    }

    private void configureFilters() {
        filterGenre.setItems(genresRepository.findAll());
        filterGenre.setItemLabelGenerator(Genres::getName);
        filterGenre.setPlaceholder("Wybierz gatunek");
        filterPlatform.setItems(platformsRepository.findAll());
        filterPlatform.setItemLabelGenerator(Platforms::getName);
        filterPlatform.setPlaceholder("Wybierz platformę");

        filterTitle.setPlaceholder("np. Wiedźmin");
        filterTitle.setClearButtonVisible(true);

        minYear.setPlaceholder("np. 2000");
        maxYear.setPlaceholder("np. 2024");

        minRating.setMin(0.0); maxRating.setMin(0.0);
        minRating.setMax(10.0); maxRating.setMax(10.0);
        minRating.setStep(0.1); maxRating.setStep(0.1);
        minRating.setPlaceholder("0.0");
        maxRating.setPlaceholder("10.0");

        search.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        addGame.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

        search.addClickListener(e -> updateList());
        clear.addClickListener(e -> {
            filterTitle.clear(); filterGenre.clear(); filterPlatform.clear();
            minYear.clear(); maxYear.clear(); minRating.clear(); maxRating.clear();
            updateList();
        });
        addGame.addClickListener(e -> createGame());
    }

    private void configureForm() {
        form.setVisible(false);
        form.setMaxWidth("1000px");
        form.getStyle().set("background", "var(--lumo-base-color)");
        form.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        form.getStyle().set("box-shadow", "var(--lumo-box-shadow-s)");
        form.getStyle().set("padding", "var(--lumo-space-m)");
        form.setOnSave(() -> { form.setVisible(false); updateList(); });
        form.setOnCancel(() -> form.setVisible(false));
    }

    private void updateList() {
        Pageable pageable = PageRequest.of(0, 100, Sort.by("title").ascending());
        Page<Games> page = gamesService.search(
                filterTitle.getValue(),
                filterGenre.getValue() != null ? filterGenre.getValue().getId() : null,
                filterPlatform.getValue() != null ? filterPlatform.getValue().getId() : null,
                minYear.getValue(), maxYear.getValue(),
                minRating.getValue() != null ? minRating.getValue().doubleValue() : null,
                maxRating.getValue() != null ? maxRating.getValue().doubleValue() : null,
                pageable
        );
        grid.setItems(page.getContent());
    }

    private void editGame(Games g) {
        if (g == null) { form.setVisible(false); return; }
        form.setGame(new Games(g.getId(), g.getTitle(), g.getDescription(), g.getReleaseYear(), g.getRating(), g.getGenre(), g.getPlatform()));
        form.setVisible(true);
    }

    private void createGame() {
        form.setGame(new Games());
        form.setVisible(true);
    }
}
