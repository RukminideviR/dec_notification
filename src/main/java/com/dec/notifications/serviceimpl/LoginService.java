package com.dec.notifications.serviceimpl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dec.notifications.dto.LoginResponse;
import com.dec.notifications.repository.UserRepository;
import com.dec.notifications.userentity.UserEntity;

@Service
public class LoginService {

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_MINUTES = 10;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public LoginResponse login(String email, String password) {
        UserEntity user = getUserOrThrow(email);

        // Handle lock
        if (user.isAccountLocked()) {
            if (user.getLockTime().plusMinutes(LOCK_MINUTES).isAfter(LocalDateTime.now())) {
                return new LoginResponse(false, "Account locked. Try again later", 0, true, false);
            } else {
                // unlock
                resetLock(user);
            }
        }

        if (!user.getPassword().equals(password)) { // <-- change to hashed password in future
            return handleFailedAttempt(user);
        }

        return handleSuccessfulLogin(user);
    }

    private LoginResponse handleFailedAttempt(UserEntity user) {
        int attempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(attempts);

        if (attempts == 2) sendLoginAlert(user, "Login Alert", "Only one attempt left.");
        if (attempts >= MAX_ATTEMPTS) return lockAccountWithOtp(user);

        userRepository.save(user);
        int attemptsLeft = MAX_ATTEMPTS - attempts;
        return new LoginResponse(false,
                attemptsLeft == 1 ? "Invalid credentials. ⚠️ Last attempt remaining"
                                  : "Invalid credentials. Attempts left: " + attemptsLeft,
                attemptsLeft, false, false);
    }

    private LoginResponse handleSuccessfulLogin(UserEntity user) {
        user.setFailedAttempts(0);
        user.setAccountLocked(false);
        user.setLastLogin(LocalDateTime.now());
        user.setLockTime(null);
        userRepository.save(user);

        sendLoginAlert(user, "Login Successful", "You have logged in successfully.");
        return new LoginResponse(true, "Login successful", MAX_ATTEMPTS, false, false);
    }

    private LoginResponse lockAccountWithOtp(UserEntity user) {
        user.setAccountLocked(true);
        user.setLockTime(LocalDateTime.now());

        String otp = generateOtp();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));

        userRepository.save(user);
        sendLoginAlert(user, "Account Locked & OTP", "Your account is locked for 10 minutes.\nOTP: " + otp);

        return new LoginResponse(false, "Account locked for 10 minutes. OTP sent.", 0, true, true);
    }

    private void resetLock(UserEntity user) {
        user.setAccountLocked(false);
        user.setFailedAttempts(0);
        user.setLockTime(null);
        userRepository.save(user);
    }

    private void sendLoginAlert(UserEntity user, String subject, String body) {
        emailService.sendEmail(user.getEmail(), subject, body);
    }

    private UserEntity getUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private String generateOtp() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    public LoginResponse verifyOtp(String email, String otp) {
        UserEntity user = getUserOrThrow(email);

        if (!user.isAccountLocked()) {
            return new LoginResponse(true, "Account is not locked", 3, false, false);
        }

        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            return new LoginResponse(false, "OTP expired. Request a new login attempt.", 0, true, true);
        }

        if (!otp.equals(user.getOtp())) {
            return new LoginResponse(false, "Invalid OTP. Try again.", 0, true, true);
        }

        resetLock(user);
        return new LoginResponse(true, "Account unlocked successfully. Please login now.", 3, false, false);
    }
}
