package com.fitnessapp.wallet.repo;

import com.fitnessapp.wallet.model.entity.WelcomeRewardSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WelcomeRewardSettingRepository extends JpaRepository<WelcomeRewardSetting, Integer> {}
