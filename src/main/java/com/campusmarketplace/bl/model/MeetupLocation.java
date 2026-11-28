package com.campusmarketplace.bl.model;

import java.io.Serializable;

public class MeetupLocation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int locationId;
    private String name;
    private String description;

    public MeetupLocation(int locationId, String name, String description) {
        this.locationId = locationId;
        this.name = name;
        this.description = description;
    }

    public int getLocationId() { return locationId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    @Override public String toString() { return name; }
}
