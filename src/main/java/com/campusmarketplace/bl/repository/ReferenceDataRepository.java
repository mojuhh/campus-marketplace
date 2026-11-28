package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Category;
import com.campusmarketplace.bl.model.MeetupLocation;
import java.util.List;

public interface ReferenceDataRepository {
    List<Category> findAllCategories();
    List<MeetupLocation> findAllMeetupLocations();
}
