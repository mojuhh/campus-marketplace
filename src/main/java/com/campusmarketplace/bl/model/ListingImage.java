package com.campusmarketplace.bl.model;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;

/**
 * Listing image metadata and binary data.
 * GRASP Information Expert on image size constraints (max 5 MB).
 */
public class ListingImage implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    private int imageId;
    private String fileName;
    private long sizeBytes;
    private byte[] data;

    public ListingImage(int imageId, String fileName, long sizeBytes) {
        this(imageId, fileName, sizeBytes, null);
    }

    public ListingImage(int imageId, String fileName, long sizeBytes, byte[] data) {
        this.imageId = imageId;
        this.fileName = fileName;
        this.sizeBytes = sizeBytes;
        this.data = data;
    }

    public boolean isValid() {
        return fileName != null && !fileName.isBlank() && sizeBytes > 0 && sizeBytes <= MAX_SIZE_BYTES;
    }

    public int getImageId() { return imageId; }
    public String getFileName() { return fileName; }
    public long getSizeBytes() { return sizeBytes; }
    public byte[] getData() { return data; }
    public void setData(byte[] data) { this.data = data; }

    public boolean hasData() {
        return data != null && data.length > 0;
    }

    public InputStream openStream() {
        if (hasData()) {
            return new ByteArrayInputStream(data);
        }
        return null;
    }
}
