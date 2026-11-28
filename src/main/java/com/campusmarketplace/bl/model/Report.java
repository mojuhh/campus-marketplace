package com.campusmarketplace.bl.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Moderation report entity.
 * GRASP Information Expert.
 */
public class Report implements Serializable {
    private static final long serialVersionUID = 1L;

    private int reportId;
    private final Student reporter;
    private final Listing targetListing;
    private final User targetUser;
    private final ReportReason reason;
    private final String details;
    private String screenshotPath;
    private ReportStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private Admin resolvedBy;
    private ActionType resolutionDecision;

    public Report(int reportId, Student reporter, Listing targetListing, User targetUser,
                  ReportReason reason, String details) {
        this.reportId = reportId;
        this.reporter = reporter;
        this.targetListing = targetListing;
        this.targetUser = targetUser;
        this.reason = reason;
        this.details = details == null ? "" : details.trim();
        this.status = ReportStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    public boolean validate() {
        return reporter != null && (targetListing != null || targetUser != null) && reason != null;
    }

    public void attachScreenshot(String path) { this.screenshotPath = path; }

    public void resolve(Admin admin) {
        resolve(admin, ActionType.DISMISS);
    }

    public void resolve(Admin admin, ActionType decision) {
        if (this.status != ReportStatus.OPEN) {
            throw new IllegalStateException("This report is already resolved.");
        }
        this.resolvedBy = admin;
        this.resolutionDecision = decision;
        this.status = (decision == ActionType.DISMISS) ? ReportStatus.DISMISSED : ReportStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
    }

    public String getTarget() {
        if (targetListing != null) return "Listing: " + targetListing.getTitle();
        if (targetUser != null) return "User: " + targetUser.getName();
        return "Unknown";
    }

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }
    public Student getReporter() { return reporter; }
    public Listing getTargetListing() { return targetListing; }
    public User getTargetUser() { return targetUser; }
    public ReportReason getReason() { return reason; }
    public String getDetails() { return details; }
    public String getScreenshotPath() { return screenshotPath; }
    public ReportStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public Admin getResolvedBy() { return resolvedBy; }
    public ActionType getResolutionDecision() { return resolutionDecision; }
}
