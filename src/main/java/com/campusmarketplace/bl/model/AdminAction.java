package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AdminAction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int actionId;
    private final Admin admin;
    private final ActionType actionType;
    private final String reason;
    private final SuspensionType suspensionType;
    private final User affectedUser;
    private final Listing affectedListing;
    private final LocalDateTime performedAt;

    public AdminAction(int actionId, Admin admin, ActionType actionType, String reason,
                       SuspensionType suspensionType, User affectedUser, Listing affectedListing) {
        this.actionId = actionId;
        this.admin = admin;
        this.actionType = actionType;
        this.reason = reason;
        this.suspensionType = suspensionType;
        this.affectedUser = affectedUser;
        this.affectedListing = affectedListing;
        this.performedAt = LocalDateTime.now();
    }

    public int getActionId() { return actionId; }
    public void setActionId(int actionId) { this.actionId = actionId; }
    public Admin getAdmin() { return admin; }
    public ActionType getActionType() { return actionType; }
    public String getReason() { return reason; }
    public SuspensionType getSuspensionType() { return suspensionType; }
    public User getAffectedUser() { return affectedUser; }
    public Listing getAffectedListing() { return affectedListing; }
    public LocalDateTime getPerformedAt() { return performedAt; }
}
