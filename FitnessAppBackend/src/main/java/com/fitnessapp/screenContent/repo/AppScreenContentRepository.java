package com.fitnessapp.screenContent.repo;

import com.fitnessapp.screenContent.model.AppScreenContentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppScreenContentRepository extends JpaRepository<AppScreenContentEntity, Long> {
    AppScreenContentEntity findByScreenKey(String screenKey);

    AppScreenContentEntity findByScreenKeyAndActiveTrue(String screenKey);
}
