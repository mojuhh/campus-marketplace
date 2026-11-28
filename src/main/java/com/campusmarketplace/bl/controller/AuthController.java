package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.AccountStatus;
import com.campusmarketplace.bl.model.Session;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.model.VerificationToken;
import com.campusmarketplace.bl.repository.UserRepository;
import com.campusmarketplace.bl.strategy.PasswordHasher;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * GRASP Controller for UC1 (Registration & Email Verification) and UC2 (Login & Session).
 */
public class AuthController {
    private static final Pattern NU_EMAIL = Pattern.compile("^[\\w.+-]+@([\\w-]+\\.)*nu\\.edu\\.pk$");

    private final UserRepository userRepo;
    private final PasswordHasher hasher;
    private Session currentSession;

    public AuthController(UserRepository userRepo, PasswordHasher hasher) {
        this.userRepo = userRepo;
        this.hasher = hasher;
    }

    public VerificationToken register(String fullName, String email, String rawPassword) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!NU_EMAIL.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException("Please use a valid university email (nu.edu.pk).");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        String studentId = cleanEmail.substring(0, cleanEmail.indexOf('@'));
        Student student = new Student(0, studentId, fullName.trim(), cleanEmail,
                hasher.hash(rawPassword), AccountStatus.PENDING_VERIFICATION);
        Student saved = (Student) userRepo.save(student);
        VerificationToken token = saved.issueToken();
        userRepo.saveToken(token);
        return token;
    }

    public void verifyEmail(String tokenCode) {
        String code = tokenCode == null ? "" : tokenCode.trim();
        VerificationToken token = userRepo.findToken(code)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired token."));
        User user = userRepo.findById(token.getUserId())
                .orElseThrow(() -> new IllegalStateException("Associated user not found."));
        user.activate(token);
        userRepo.save(user);
        userRepo.saveToken(token);
    }

    public Session login(String email, String rawPassword) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (cleanEmail.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Enter email and password.");
        }
        User user = userRepo.findByEmail(cleanEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (user.getStatus() == AccountStatus.DELETED) {
            throw new IllegalStateException("This account has been deleted.");
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new IllegalStateException("Account is suspended (" + user.getSuspensionType() + ").");
        }
        if (user.getStatus() == AccountStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException("Please verify your university email before logging in.");
        }
        if (user.isLocked()) {
            throw new IllegalStateException("Account locked for 15 minutes after 3 failed attempts.");
        }

        if (!user.verifyPassword(rawPassword, hasher)) {
            user.recordFailedLogin();
            userRepo.save(user);
            if (user.isLocked()) {
                throw new IllegalStateException("Account locked for 15 minutes after 3 failed attempts.");
            }
            throw new IllegalArgumentException("Invalid email or password (" + user.getRemainingAttempts() + " attempts left).");
        }

        user.resetFailures();
        userRepo.save(user);
        currentSession = user.createSession();
        return currentSession;
    }

    public void logout() {
        currentSession = null;
    }

    public User getCurrentUser() {
        return currentSession != null ? currentSession.getUser() : null;
    }

    public Student getCurrentStudent() {
        User u = getCurrentUser();
        return (u instanceof Student s) ? s : null;
    }

    public Session getCurrentSession() {
        return currentSession;
    }
}
