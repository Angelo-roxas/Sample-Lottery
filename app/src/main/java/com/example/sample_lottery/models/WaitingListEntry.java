package com.example.sample_lottery.models;

import java.util.Date;

public class WaitingListEntry {
    private String entryId;
    private String eventId;
    private String userId;
    private Date joinedAt;
    private boolean geolocationVerified;
    private double latitude;
    private double longitude;
    private String locationDescription;
    private LotteryStatus lotteryStatus;
    private Date notificationSentAt;
    private Date responseReceivedAt;
    private boolean responded;
    private boolean accepted;
    
    public enum LotteryStatus {
        WAITING,
        SELECTED,
        NOT_SELECTED,
        DECLINED,
        CONFIRMED
    }
    
    // Default constructor for Firestore
    public WaitingListEntry() {}
    
    public WaitingListEntry(String entryId, String eventId, String userId) {
        this.entryId = entryId;
        this.eventId = eventId;
        this.userId = userId;
        this.joinedAt = new Date();
        this.lotteryStatus = LotteryStatus.WAITING;
        this.geolocationVerified = false;
        this.responded = false;
        this.accepted = false;
    }
    
    // Getters and Setters
    public String getEntryId() {
        return entryId;
    }
    
    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public Date getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(Date joinedAt) {
        this.joinedAt = joinedAt;
    }
    
    public boolean isGeolocationVerified() {
        return geolocationVerified;
    }
    
    public void setGeolocationVerified(boolean geolocationVerified) {
        this.geolocationVerified = geolocationVerified;
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public String getLocationDescription() {
        return locationDescription;
    }
    
    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }
    
    public LotteryStatus getLotteryStatus() {
        return lotteryStatus;
    }
    
    public void setLotteryStatus(LotteryStatus lotteryStatus) {
        this.lotteryStatus = lotteryStatus;
    }
    
    public Date getNotificationSentAt() {
        return notificationSentAt;
    }
    
    public void setNotificationSentAt(Date notificationSentAt) {
        this.notificationSentAt = notificationSentAt;
    }
    
    public Date getResponseReceivedAt() {
        return responseReceivedAt;
    }
    
    public void setResponseReceivedAt(Date responseReceivedAt) {
        this.responseReceivedAt = responseReceivedAt;
    }
    
    public boolean isResponded() {
        return responded;
    }
    
    public void setResponded(boolean responded) {
        this.responded = responded;
    }
    
    public boolean isAccepted() {
        return accepted;
    }
    
    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }
}


