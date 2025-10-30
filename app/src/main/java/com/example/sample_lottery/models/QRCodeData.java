package com.example.sample_lottery.models;

import java.util.Date;

public class QRCodeData {
    private String eventId;
    private String qrCodeId;
    private String qrCodeUrl;
    private Date createdAt;
    private Date expiresAt;
    private boolean isActive;
    private int scanCount;
    
    // Default constructor for Firestore
    public QRCodeData() {}
    
    public QRCodeData(String eventId, String qrCodeId, String qrCodeUrl) {
        this.eventId = eventId;
        this.qrCodeId = qrCodeId;
        this.qrCodeUrl = qrCodeUrl;
        this.createdAt = new Date();
        this.isActive = true;
        this.scanCount = 0;
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getQrCodeId() {
        return qrCodeId;
    }
    
    public void setQrCodeId(String qrCodeId) {
        this.qrCodeId = qrCodeId;
    }
    
    public String getQrCodeUrl() {
        return qrCodeUrl;
    }
    
    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getScanCount() {
        return scanCount;
    }
    
    public void setScanCount(int scanCount) {
        this.scanCount = scanCount;
    }
}


