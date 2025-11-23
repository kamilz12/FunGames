package com.zpwj.fungames.frontend.views.auth;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.service.FrontendAuthService;
import com.zpwj.fungames.frontend.views.DashboardView;

@Route("login")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final FrontendAuthService authService;
    private final TextField usernameField;
    private final PasswordField passwordField;

    public LoginView(FrontendAuthService authService) {
        this.authService = authService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Logowanie");

        usernameField = new TextField("Nazwa użytkownika");
        usernameField.setWidth("300px");

        passwordField = new PasswordField("Hasło");
        passwordField.setWidth("300px");

        Button loginButton = new Button("Zaloguj", e -> login());
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setWidth("300px");

        Button registerButton = new Button("Zarejestruj się", e ->
            getUI().ifPresent(ui -> ui.navigate(RegisterView.class))
        );
        registerButton.setWidth("300px");

        add(title, usernameField, passwordField, loginButton, registerButton);
    }

    private void login() {
        String username = usernameField.getValue();
        String password = passwordField.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            Notification.show("Wypełnij wszystkie pola")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            authService.login(new AuthRequest(username, password));
            Notification.show("Zalogowano pomyślnie!")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate(DashboardView.class));
        } catch (Exception e) {
            Notification.show("Błąd logowania: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Jeśli użytkownik jest już zalogowany, przekieruj go na dashboard
        if (SecurityContextHolder.isAuthenticated()) {
            event.forwardTo(DashboardView.class);
        }
    }
}

