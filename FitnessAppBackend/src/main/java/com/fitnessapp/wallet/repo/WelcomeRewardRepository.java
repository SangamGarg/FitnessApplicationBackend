package com.fitnessapp.wallet.repo;

import com.fitnessapp.wallet.model.entity.WelcomeReward;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WelcomeRewardRepository extends JpaRepository<WelcomeReward, String> {}
