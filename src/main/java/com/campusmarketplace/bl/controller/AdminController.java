package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.AccountStatus;
import com.campusmarketplace.bl.model.ActionType;
import com.campusmarketplace.bl.model.Admin;
import com.campusmarketplace.bl.model.AdminAction;
import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.Report;
import com.campusmarketplace.bl.model.ReportReason;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.model.SuspensionType;
import com.campusmarketplace.bl.model.User;
import com.campusmarketplace.bl.repository.ListingRepository;
import com.campusmarketplace.bl.repository.ReportRepository;
import com.campusmarketplace.bl.repository.UserRepository;
import java.util.List;
import java.util.Locale;

/**
 * GRASP Controller for reporting, UC11 (Reports Dashboard), and UC12 (User Management).
 */
public class AdminController {
    private final ReportRepository reportRepo;
    private final UserRepository userRepo;
    private final ListingRepository listingRepo;
    private final NotificationService notificationService;

    public AdminController(ReportRepository reportRepo, UserRepository userRepo,
                           ListingRepository listingRepo, NotificationService notificationService) {
        this.reportRepo = reportRepo;
        this.userRepo = userRepo;
        this.listingRepo = listingRepo;
        this.notificationService = notificationService;
    }

    public Report fileReport(Student reporter, Listing targetListing, User targetUser,
                             ReportReason reason, String details) {
        if (reporter == null) throw new IllegalStateException("You must be logged in to file a report.");
        Report report = reporter.fileReport(targetListing, targetUser, reason, details);
        return reportRepo.save(report);
    }

    public List<Report> getAllReports() {
        return reportRepo.findAll();
    }

    public AdminAction applyReportDecision(Admin admin, Report report, ActionType decision, String note) {
        if (admin == null) throw new IllegalStateException("Admin session required.");
        AdminAction action = admin.performAction(report, decision, note);
        reportRepo.save(report);
        reportRepo.saveAction(action);
        if (decision == ActionType.REMOVE_LISTING && report.getTargetListing() != null) {
            listingRepo.save(report.getTargetListing());
            notificationService.notifyUser(report.getTargetListing().getSeller(),
                    "Your listing '" + report.getTargetListing().getTitle() + "' was removed by moderation.");
        } else if (decision == ActionType.WARN_USER) {
            User target = report.getTargetUser() != null ? report.getTargetUser()
                    : (report.getTargetListing() != null ? report.getTargetListing().getSeller() : null);
            notificationService.notifyUser(target, "Moderation warning: " + report.getReason().getLabel());
        }
        return action;
    }

    public List<User> searchUsers(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return userRepo.findAll().stream()
                .filter(u -> u.getStatus() != AccountStatus.DELETED)
                .filter(u -> !(u instanceof Admin))
                .filter(u -> q.isEmpty()
                        || u.getName().toLowerCase(Locale.ROOT).contains(q)
                        || u.getUniversityEmail().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public AdminAction suspendUser(Admin admin, User target, SuspensionType type, String reason) {
        if (admin == null) throw new IllegalStateException("Admin session required.");
        AdminAction action = admin.performAction(target, reason, type);
        userRepo.save(target);
        reportRepo.saveAction(action);
        return action;
    }

    public AdminAction reactivateUser(Admin admin, User target) {
        if (admin == null) throw new IllegalStateException("Admin session required.");
        AdminAction action = admin.performAction(target, "Reactivated by admin", SuspensionType.NONE);
        userRepo.save(target);
        reportRepo.saveAction(action);
        return action;
    }

    public void deleteUser(Admin admin, User target) {
        if (admin == null) throw new IllegalStateException("Admin session required.");
        if (target == null) throw new IllegalArgumentException("Select a user first.");
        target.markDeleted();
        userRepo.delete(target.getUserId());
        reportRepo.saveAction(new AdminAction(0, admin, ActionType.DELETE_USER, "Account deleted", SuspensionType.NONE, target, null));
    }
}
