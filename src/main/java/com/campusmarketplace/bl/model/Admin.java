package com.campusmarketplace.bl.model;

/**
 * Admin user entity.
 * GRASP Creator for AdminAction.
 */
public class Admin extends User {
    private static final long serialVersionUID = 1L;

    private int adminId;

    public Admin(int userId, int adminId, String name, String universityEmail,
                 String passwordHash, AccountStatus status) {
        super(userId, name, universityEmail, passwordHash, status);
        this.adminId = adminId;
    }

    public AdminAction performAction(Report report, ActionType decision, String note) {
        if (report == null) throw new IllegalArgumentException("Report is required.");
        if (decision == ActionType.REMOVE_LISTING && report.getTargetListing() == null) {
            throw new IllegalArgumentException("Remove listing applies to listing reports only.");
        }
        report.resolve(this, decision);
        if (decision == ActionType.REMOVE_LISTING && report.getTargetListing() != null) {
            report.getTargetListing().remove();
        }
        return new AdminAction(0, this, decision, note, SuspensionType.NONE,
                report.getTargetUser(), report.getTargetListing());
    }

    public AdminAction performAction(User user, String reason, SuspensionType type) {
        if (user == null) throw new IllegalArgumentException("Target user is required.");
        ActionType actionType;
        if (type == null || type == SuspensionType.NONE) {
            user.reactivate();
            actionType = ActionType.REACTIVATE_USER;
        } else {
            user.suspend(type);
            actionType = ActionType.SUSPEND_USER;
        }
        return new AdminAction(0, this, actionType, reason,
                type == null ? SuspensionType.NONE : type, user, null);
    }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    @Override
    public String getRole() { return "ADMIN"; }
}
