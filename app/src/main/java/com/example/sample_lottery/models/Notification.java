package com.example.sample_lottery.models;

import java.util.Date;

public class Notification {
    private String notificationId;
    private String recipientId;
    private String eventId;
    private String title;
    private String message;
    private NotificationType type;
    private NotificationStatus status;
    private Date createdAt;
    private Date sentAt;
    private Date readAt;
    private String actionRequired; // "ACCEPT_DECLINE", "VIEW_EVENT", etc.
    private String actionData; // JSON string with additional data
    
    public enum NotificationType {
        LOTTERY_SELECTED,
        LOTTERY_NOT_SELECTED,
        EVENT_CANCELLED,
        EVENT_UPDATED,
        REGISTRATION_REMINDER,
        EVENT_REMINDER,
        ADMIN_MESSAGE
    }
    
    public enum NotificationStatus {
        PENDING,
        SENT,
        DELIVERED,
        READ,
        FAILED
    }
    
    // Default constructor for Firestore
    public Notification() {}
    
    public Notification(String notificationId, String recipientId, String eventId, 
                       String title, String message, NotificationType type) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.eventId = eventId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.status = NotificationStatus.PENDING;
        this.createdAt = new Date();
    }
    
    // Getters and Setters
    public String getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }
    
    public String getRecipientId() {
        return recipientId;
    }
    
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public NotificationType getType() {
        return type;
    }
    
    public void setType(NotificationType type) {
        this.type = type;
    }
    
    public NotificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(Date sentAt) {
        this.sentAt = sentAt;
    }
    
    public Date getReadAt() {
        return readAt;
    }
    
    public void setReadAt(Date readAt) {
        this.readAt = readAt;
    }
    
    public String getActionRequired() {
        return actionRequired;
    }
    
    public void setActionRequired(String actionRequired) {
        this.actionRequired = actionRequired;
    }
    
    public String getActionData() {
        return actionData;
    }
    
    public void setActionData(String actionData) {
        this.actionData = actionData;
    }
}


