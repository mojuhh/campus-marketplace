package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Email verification token.
 * GRASP Information Expert on token validity and expiration.
 */
public class VerificationToken implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String token;
    private final int userId;
    private final LocalDateTime issuedAt;
    private final LocalDateTime expiresAt;
    private boolean used;

    public VerificationToken(String token, int userId, LocalDateTime issuedAt, LocalDateTime expiresAt) {
        this.token = token;
        this.userId = userId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.used = false;
    }

    public boolean isValid() {
        return !used && LocalDateTime.now().isBefore(expiresAt);
    }

    public void markUsed() { this.used = true; }

    public String getToken() { return token; }
    public int getUserId() { return userId; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isUsed() { return used; }
}
