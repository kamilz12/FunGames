package com.zpwj.fungames;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@PWA(
        name = "FunGames",
        shortName = "FunGames",
        description = "Baza ulubionych gier"
)
public class FunGamesApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(FunGamesApplication.class, args);
    }

}
