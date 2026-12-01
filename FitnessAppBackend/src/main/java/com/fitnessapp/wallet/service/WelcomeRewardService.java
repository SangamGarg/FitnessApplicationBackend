package com.fitnessapp.wallet.service;

import com.fitnessapp.wallet.model.entity.WelcomeReward;
import com.fitnessapp.wallet.model.entity.WelcomeRewardSetting;
import com.fitnessapp.wallet.repo.WelcomeRewardRepository;
import com.fitnessapp.wallet.repo.WelcomeRewardSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class WelcomeRewardService {
    private final WelcomeRewardRepository rewards;
    private final WelcomeRewardSettingRepository settings;
    private final AppWalletService wallet;
    @Value("${wallet.welcome-coins.amount:150}")
    private long amount;

    private static final String DEFAULT_TITLE = "Woohoo!";
    private static final String DEFAULT_MESSAGE = "You received {coins} welcome coins!";
    private static final String DEFAULT_BUTTON = "Awesome!";
    public record Settings(boolean enabled, long amountCoins, String title, String message, String buttonText) {}
    public record Message(long amountCoins, String title, String message, String buttonText) {}

    @Transactional(readOnly = true)
    public Settings getSettings() {
        return toSettings(settings.findById(1).orElseGet(WelcomeRewardSetting::new));
    }

    @Transactional
    public Settings updateSettings(Boolean enabled, String title, String message, String buttonText) {
        WelcomeRewardSetting setting = settings.findById(1).orElseGet(WelcomeRewardSetting::new);
        if (enabled != null) setting.setEnabled(enabled);
        if (title != null) setting.setTitle(title.trim());
        if (message != null) setting.setMessage(message.trim());
        if (buttonText != null) setting.setButtonText(buttonText.trim());
        settings.save(setting);
        return toSettings(setting);
    }

    private Settings toSettings(WelcomeRewardSetting setting) {
        return new Settings(setting.isEnabled(), amount, fallback(setting.getTitle(), DEFAULT_TITLE),
                fallback(setting.getMessage(), DEFAULT_MESSAGE), fallback(setting.getButtonText(), DEFAULT_BUTTON));
    }

    private String fallback(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    @Transactional
    public void awardForNewUser(String userId) {
        if (!getSettings().enabled()) return;
        if (amount <= 0) throw new IllegalStateException("wallet.welcome-coins.amount must be positive");
        wallet.creditForBusiness(userId, amount, "Welcome signup reward", "WELCOME_SIGNUP", "WELCOME_SIGNUP");
        rewards.save(new WelcomeReward(userId, amount));
    }

    @Transactional(readOnly = true)
    public Message pendingMessage(String userId) {
        return rewards.findById(userId).filter(r -> r.getAcknowledgedAt() == null)
                .map(r -> {
                    Settings config = getSettings();
                    return new Message(r.getAmountCoins(), config.title(),
                            config.message().replace("{coins}", Long.toString(r.getAmountCoins())), config.buttonText());
                })
                .orElse(null);
    }

    @Transactional
    public void acknowledge(String userId) {
        rewards.findById(userId).ifPresent(r -> { if (r.getAcknowledgedAt() == null) r.setAcknowledgedAt(Instant.now()); });
    }
}
