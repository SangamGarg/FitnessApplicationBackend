package com.fitnessapp.wallet.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_welcome_reward_setting")
@Getter
@Setter
@NoArgsConstructor
public class WelcomeRewardSetting {
    @Id
    private Integer id = 1;
    @Column(nullable = false)
    private boolean enabled = true;

    private String title;
    private String message;
    private String buttonText;

}
