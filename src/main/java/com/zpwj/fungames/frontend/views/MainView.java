package com.zpwj.fungames.frontend.views;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import com.zpwj.fungames.frontend.views.auth.LoginView;

@Route("")
public class MainView implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (SecurityContextHolder.isAuthenticated()) {
            // Jeśli użytkownik jest zalogowany, przekieruj na dashboard
            event.forwardTo(DashboardView.class);
        } else {
            // Jeśli nie jest zalogowany, przekieruj na stronę logowania
            event.forwardTo(LoginView.class);
        }
    }
}
