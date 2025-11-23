package com.zpwj.fungames.frontend.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.FrontendAuthService;
import com.zpwj.fungames.frontend.views.auth.LoginView;

@Route(value = "dashboard", layout = MainLayout.class)
public class DashboardView extends VerticalLayout implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(LoginView.class);
        }
    }

    public DashboardView() {
        setSizeFull();
        setPadding(true);

        H1 title = new H1("Dashboard");
        Paragraph welcome = new Paragraph("Witaj w FunGames - bazie ulubionych gier!");

        String username = SecurityContextHolder.getUsername();
        Paragraph userInfo = new Paragraph("Zalogowany jako: " + username);

        // Dodaj informacje o roli użytkownika
        if (SecurityContextHolder.isAdmin()) {
            Paragraph roleInfo = new Paragraph("Rola: Administrator");
            roleInfo.getStyle().set("color", "var(--lumo-primary-color)").set("font-weight", "bold");
            add(title, welcome, userInfo, roleInfo);

            // Sekcja dla administratorów
            H1 adminSection = new H1("Panel Administratora");
            adminSection.getStyle().set("margin-top", "var(--lumo-space-l)");

            Paragraph adminInstructions = new Paragraph(
                "Jako administrator masz dostęp do:\n" +
                "• Zarządzania gatunkami gier\n" +
                "• Zarządzania platformami\n" +
                "• Zarządzania wydawcami\n" +
                "• Przeglądania wszystkich recenzji użytkowników\n" +
                "• Moderacji zawartości"
            );
            adminInstructions.getStyle().set("white-space", "pre-line");

            add(adminSection, adminInstructions);
        } else {
            Paragraph roleInfo = new Paragraph("Rola: Użytkownik");
            add(title, welcome, userInfo, roleInfo);
        }

        // Sekcja ogólna dla wszystkich użytkowników
        H1 generalSection = new H1("Twoje opcje");
        generalSection.getStyle().set("margin-top", "var(--lumo-space-l)");

        Paragraph instructions = new Paragraph(
            "Dostępne funkcjonalności:\n" +
            "• Przeglądanie katalogu gier\n" +
            "• Dodawanie gier do swojej biblioteki\n" +
            "• Pisanie i czytanie recenzji\n" +
            "• Zarządzanie swoją kolekcją gier"
        );
        instructions.getStyle().set("white-space", "pre-line");

        add(generalSection, instructions);
    }
}

