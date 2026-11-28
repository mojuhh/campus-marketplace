package com.campusmarketplace.bl.model;

import com.campusmarketplace.bl.strategy.PasswordHasher;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base user entity.
 * GRASP Information Expert & Creator (creates Session and Notification).
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCKOUT_MINUTES = 15;

    private int userId;
    private String name;
    private String universityEmail;
    private String passwordHash;
    private AccountStatus status;
    private int failedLoginCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private SuspensionType suspensionType = SuspensionType.NONE;

    protected User(int userId, String name, String universityEmail, String passwordHash, AccountStatus status) {
        this.userId = userId;
        this.name = name;
        this.universityEmail = universityEmail;
        this.passwordHash = passwordHash;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public boolean verifyPassword(String pw, PasswordHasher hasher) {
        if (hasher == null) throw new IllegalArgumentException("PasswordHasher is required");
        return hasher.matches(pw, this.passwordHash);
    }

    public boolean isLocked() {
        if (lockedUntil == null) return false;
        if (LocalDateTime.now().isAfter(lockedUntil)) {
            lockedUntil = null;
            failedLoginCount = 0;
            return false;
        }
        return true;
    }

    public void recordFailedLogin() {
        failedLoginCount++;
        if (failedLoginCount >= MAX_FAILED_ATTEMPTS) {
            lockedUntil = LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES);
        }
    }

    public void resetFailures() {
        failedLoginCount = 0;
        lockedUntil = null;
    }

    public int getRemainingAttempts() {
        return Math.max(0, MAX_FAILED_ATTEMPTS - failedLoginCount);
    }

    public Session createSession() {
        return new Session(UUID.randomUUID().toString(), this);
    }

    public Notification createNotification(String text) {
        return createNotification(text, Channel.IN_APP);
    }

    public Notification createNotification(String text, Channel channel) {
        return new Notification(0, this.userId, text, channel);
    }

    public void activate(VerificationToken token) {
        if (token == null || !token.isValid()) {
            throw new IllegalStateException("Invalid or expired verification token.");
        }
        token.markUsed();
        this.status = AccountStatus.ACTIVE;
    }

    public void suspend(SuspensionType type) {
        if (type == null || type == SuspensionType.NONE) {
            throw new IllegalArgumentException("Valid suspension type required.");
        }
        this.suspensionType = type;
        this.status = AccountStatus.SUSPENDED;
    }

    public void reactivate() {
        this.suspensionType = SuspensionType.NONE;
        this.status = AccountStatus.ACTIVE;
        resetFailures();
    }

    public void markDeleted() {
        this.status = AccountStatus.DELETED;
    }

    public abstract String getRole();

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUniversityEmail() { return universityEmail; }
    public void setUniversityEmail(String universityEmail) { this.universityEmail = universityEmail; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public int getFailedLoginCount() { return failedLoginCount; }
    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public SuspensionType getSuspensionType() { return suspensionType; }
}
