package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * SOLID Principles Applied:
 * - SRP (Single Responsibility Principle): Odpowiada TYLKO za dostęp do danych Games
 * - ISP (Interface Segregation Principle): Rozszerza tylko potrzebne interfejsy
 *   (JpaRepository dla CRUD + JpaSpecificationExecutor dla złożonych zapytań)
 * - OCP (Open/Closed Principle): Można rozszerzać o nowe metody bez modyfikacji kodu
 */
@Repository
public interface GamesRepository extends JpaRepository<Games, Long>, JpaSpecificationExecutor<Games> {
    // ISP: Używamy tylko interfejsów, które są nam potrzebne
}

