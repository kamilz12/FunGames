package com.zpwj.fungames.frontend.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.FrontendAuthService;
import com.zpwj.fungames.frontend.views.auth.LoginView;
import com.zpwj.fungames.frontend.views.games.GamesView;
import com.zpwj.fungames.frontend.views.genres.GenresView;
import com.zpwj.fungames.frontend.views.library.LibraryView;
import com.zpwj.fungames.frontend.views.platforms.PlatformsView;
import com.zpwj.fungames.frontend.views.publishers.PublishersView;
import com.zpwj.fungames.frontend.views.reviews.ReviewsView;

public class MainLayout extends AppLayout {

    private final FrontendAuthService authService;

    public MainLayout(FrontendAuthService authService) {
        this.authService = authService;
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("FunGames");
        logo.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        String username = SecurityContextHolder.getUsername();

        Button logoutButton = new Button("Wyloguj (" + username + ")", e -> {
            authService.logout();
            getUI().ifPresent(ui -> ui.navigate(LoginView.class));
        });

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, logoutButton);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink dashboardLink = new RouterLink("Dashboard", DashboardView.class);
        RouterLink gamesLink = new RouterLink("Gry", GamesView.class);
        RouterLink libraryLink = new RouterLink("Moja biblioteka", LibraryView.class);

        VerticalLayout navigation = new VerticalLayout(
                dashboardLink,
                gamesLink,
                libraryLink
        );

        if (SecurityContextHolder.isAdmin()) {
            RouterLink genresLink = new RouterLink("Gatunki", GenresView.class);
            RouterLink platformsLink = new RouterLink("Platformy", PlatformsView.class);
            RouterLink publishersLink = new RouterLink("Wydawcy", PublishersView.class);
            RouterLink reviewsLink = new RouterLink("Wszystkie recenzje", ReviewsView.class);

            navigation.add(genresLink, platformsLink, publishersLink, reviewsLink);
        }

        navigation.getStyle().set("padding", "var(--lumo-space-m)");

        addToDrawer(navigation);
    }
}

