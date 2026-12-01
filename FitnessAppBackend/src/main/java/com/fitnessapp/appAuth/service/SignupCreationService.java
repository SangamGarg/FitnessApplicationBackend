package com.fitnessapp.appAuth.service;

import com.fitnessapp.appAuth.model.entity.UserEntity;
import com.fitnessapp.appAuth.model.enums.MobileAccountStatus;
import com.fitnessapp.appAuth.repo.UserRepo;
import com.fitnessapp.wallet.service.WelcomeRewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignupCreationService {
    private final UserRepo users;
    private final AppOtpService otp;
    private final WelcomeRewardService rewards;

    @Transactional
    public UserEntity create(String uid, String email) {
        if (!otp.consumeSignupVerification(email)) throw new SignupVerificationException();
        UserEntity user = new UserEntity();
        user.setId(uid);
        user.setEmail(email);
        user.setAccountStatus(MobileAccountStatus.ACTIVE);
        users.saveAndFlush(user);
        rewards.awardForNewUser(uid);
        return user;
    }

    public static class SignupVerificationException extends RuntimeException {}
}
