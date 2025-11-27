package com.zpwj.fungames.frontend.views.auth;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.Request.RegisterRequest;
import com.zpwj.fungames.frontend.service.FrontendAuthService;
import com.zpwj.fungames.frontend.views.DashboardView;

@Route("register")
public class RegisterView extends VerticalLayout {

    private final FrontendAuthService authService;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField;

    public RegisterView(FrontendAuthService authService) {
        this.authService = authService;

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Rejestracja");

        usernameField = new TextField("Nazwa użytkownika");
        usernameField.setWidth("300px");

        passwordField = new PasswordField("Hasło");
        passwordField.setWidth("300px");

        confirmPasswordField = new PasswordField("Potwierdź hasło");
        confirmPasswordField.setWidth("300px");

        Button registerButton = new Button("Zarejestruj", e -> register());
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.setWidth("300px");

        Button backButton = new Button("Wróć do logowania", e ->
                getUI().ifPresent(ui -> ui.navigate(LoginView.class))
        );
        backButton.setWidth("300px");

        add(title, usernameField, passwordField, confirmPasswordField, registerButton, backButton);
    }

    private void register() {
        String username = usernameField.getValue();
        String password = passwordField.getValue();
        String confirmPassword = confirmPasswordField.getValue();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Notification.show("Wypełnij wszystkie pola")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (!password.equals(confirmPassword)) {
            Notification.show("Hasła nie są identyczne!")
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        try {
            authService.register(new RegisterRequest(username, password, confirmPassword));
            Notification.show("Rejestracja przebiegła pomyślnie!")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate(DashboardView.class));
        } catch (Exception e) {
            Notification.show("Błąd rejestracji: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}

