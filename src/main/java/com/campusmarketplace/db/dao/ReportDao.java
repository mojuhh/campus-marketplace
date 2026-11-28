package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.AdminAction;
import com.campusmarketplace.bl.model.Report;
import com.campusmarketplace.bl.repository.ReportRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReportDao implements ReportRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Report save(Report report) {
        if (report == null) throw new DataAccessException("Cannot save null report.");
        if (report.getReportId() <= 0) {
            report.setReportId(db.nextId());
        }
        db.getState().reports.put(report.getReportId(), report);
        db.commit();
        return report;
    }

    @Override
    public synchronized Optional<Report> findById(int reportId) {
        return Optional.ofNullable(db.getState().reports.get(reportId));
    }

    @Override
    public synchronized List<Report> findAll() {
        return new ArrayList<>(db.getState().reports.values());
    }

    @Override
    public synchronized AdminAction saveAction(AdminAction action) {
        if (action == null) throw new DataAccessException("Cannot save null admin action.");
        if (action.getActionId() <= 0) {
            action.setActionId(db.nextId());
        }
        db.getState().adminActions.add(action);
        db.commit();
        return action;
    }

    @Override
    public synchronized List<AdminAction> findAllActions() {
        return new ArrayList<>(db.getState().adminActions);
    }
}
