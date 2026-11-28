package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Category;
import com.campusmarketplace.bl.model.MeetupLocation;
import com.campusmarketplace.bl.repository.ReferenceDataRepository;
import com.campusmarketplace.db.DatabaseManager;
import java.util.List;

public class ReferenceDataDao implements ReferenceDataRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public List<Category> findAllCategories() {
        return List.copyOf(db.getState().categories);
    }

    @Override
    public List<MeetupLocation> findAllMeetupLocations() {
        return List.copyOf(db.getState().locations);
    }
}
