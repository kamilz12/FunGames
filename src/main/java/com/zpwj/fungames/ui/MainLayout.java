package com.zpwj.fungames.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {
    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("FunGames");
        logo.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

        DrawerToggle toggle = new DrawerToggle();

        TextField search = new TextField();
        search.setPlaceholder("Szukaj...");
        search.setClearButtonVisible(true);
        search.setWidth("260px");

        Button addGameTop = new Button("Dodaj grę");
        addGameTop.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout left = new HorizontalLayout(toggle, logo);
        left.setAlignItems(Alignment.CENTER);

        HorizontalLayout right = new HorizontalLayout(search, addGameTop);
        right.setAlignItems(Alignment.CENTER);
        right.setSpacing(true);

        HorizontalLayout header = new HorizontalLayout(left, right);
        header.setDefaultVerticalComponentAlignment(Alignment.CENTER);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.addClassNames(LumoUtility.Padding.Vertical.SMALL, LumoUtility.Padding.Horizontal.MEDIUM);
        header.getStyle().set("flex-wrap", "wrap");
        header.getStyle().set("box-shadow", "var(--lumo-box-shadow-s)");
        header.getStyle().set("background", "var(--lumo-contrast-10pct)");

        addToNavbar(header);
    }

    private void createDrawer() {
        addToDrawer(new RouterLink("Gry", com.zpwj.fungames.ui.games.GamesView.class));
    }
}
