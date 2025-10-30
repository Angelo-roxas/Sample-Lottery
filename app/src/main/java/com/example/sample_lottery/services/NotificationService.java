package com.example.sample_lottery.services;

import android.util.Log;

import com.example.sample_lottery.models.Notification;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class NotificationService {
    private static final String TAG = "NotificationService";
    private DatabaseService databaseService;
    
    public NotificationService() {
        databaseService = new DatabaseService();
    }
    
    public interface NotificationCallback {
        void onSuccess();
        void onFailure(String error);
    }
    
    public void sendNotification(Notification notification, NotificationCallback callback) {
        Log.d(TAG, "Sending notification: " + notification.getTitle());
        
        databaseService.createNotification(notification, task -> {
            if (task.isSuccessful()) {
                Log.d(TAG, "Notification saved successfully");
                // Here you would typically integrate with Firebase Cloud Messaging
                // to send push notifications to the user's device
                sendPushNotification(notification);
                
                if (callback != null) {
                    callback.onSuccess();
                }
            } else {
                Log.e(TAG, "Failed to save notification", task.getException());
                if (callback != null) {
                    callback.onFailure("Failed to save notification");
                }
            }
        });
    }
    
    public void getNotificationsForUser(String userId, OnCompleteListener<QuerySnapshot> listener) {
        databaseService.getNotificationsForUser(userId, listener);
    }
    
    public void markNotificationAsRead(String notificationId, NotificationCallback callback) {
        databaseService.getNotificationById(notificationId, task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                Notification notification = task.getResult().toObject(Notification.class);
                if (notification != null) {
                    notification.setStatus(Notification.NotificationStatus.READ);
                    notification.setReadAt(new java.util.Date());
                    
                    databaseService.updateNotification(notification, task1 -> {
                        if (task1.isSuccessful()) {
                            if (callback != null) {
                                callback.onSuccess();
                            }
                        } else {
                            if (callback != null) {
                                callback.onFailure("Failed to mark notification as read");
                            }
                        }
                    });
                }
            } else {
                if (callback != null) {
                    callback.onFailure("Notification not found");
                }
            }
        });
    }
    
    public void sendBulkNotification(List<String> userIds, String title, String message, 
                                   Notification.NotificationType type, NotificationCallback callback) {
        int totalNotifications = userIds.size();
        AtomicInteger completedNotifications = new AtomicInteger(0);
        
        for (String userId : userIds) {
            Notification notification = new Notification(
                    generateNotificationId(),
                    userId,
                    null, // No specific event
                    title,
                    message,
                    type
            );
            
            sendNotification(notification, new NotificationCallback() {
                @Override
                public void onSuccess() {
                    int currentCount = completedNotifications.incrementAndGet();
                    if (currentCount == totalNotifications) {
                        if (callback != null) {
                            callback.onSuccess();
                        }
                    }
                }
                
                @Override
                public void onFailure(String error) {
                    int currentCount = completedNotifications.incrementAndGet();
                    Log.e(TAG, "Failed to send notification to user " + userId + ": " + error);
                    if (currentCount == totalNotifications) {
                        if (callback != null) {
                            callback.onSuccess(); // Still call success even if some failed
                        }
                    }
                }
            });
        }
    }
    
    private void sendPushNotification(Notification notification) {
        // This would integrate with Firebase Cloud Messaging
        // For now, we'll just log the notification
        Log.d(TAG, "Push notification would be sent to user: " + notification.getRecipientId());
        Log.d(TAG, "Title: " + notification.getTitle());
        Log.d(TAG, "Message: " + notification.getMessage());
        
        // In a real implementation, you would:
        // 1. Get the user's FCM token
        // 2. Send the notification via FCM
        // 3. Update the notification status based on delivery
    }
    
    private String generateNotificationId() {
        return "notification_" + System.currentTimeMillis() + "_" + new java.util.Random().nextInt(1000);
    }
}
