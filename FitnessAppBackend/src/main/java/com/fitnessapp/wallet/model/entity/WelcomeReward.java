package com.fitnessapp.wallet.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "app_welcome_rewards")
@Getter @Setter @NoArgsConstructor
public class WelcomeReward {
    @Id
    @Column(name = "user_id", length = 128)
    private String userId;
    @Column(nullable = false)
    private long amountCoins;
    private Instant acknowledgedAt;
    public WelcomeReward(String userId, long amountCoins) {
        this.userId = userId;
        this.amountCoins = amountCoins;
    }
}
