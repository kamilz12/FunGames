package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Games;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GamesRepository extends JpaRepository<Games, Long>, JpaSpecificationExecutor<Games> {

}

