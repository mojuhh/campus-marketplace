package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.AdminAction;
import com.campusmarketplace.bl.model.Report;
import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    Report save(Report report);
    Optional<Report> findById(int reportId);
    List<Report> findAll();
    AdminAction saveAction(AdminAction action);
    List<AdminAction> findAllActions();
}
