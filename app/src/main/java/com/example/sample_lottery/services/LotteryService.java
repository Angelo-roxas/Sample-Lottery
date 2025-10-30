package com.example.sample_lottery.services;

import android.util.Log;

import com.example.sample_lottery.models.Event;
import com.example.sample_lottery.models.Notification;
import com.example.sample_lottery.models.WaitingListEntry;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

public class LotteryService {
    private static final String TAG = "LotteryService";
    private DatabaseService databaseService;
    private NotificationService notificationService;
    
    public LotteryService() {
        databaseService = new DatabaseService();
        notificationService = new NotificationService();
    }
    
    public interface LotteryCallback {
        void onSuccess(List<String> selectedUserIds);
        void onFailure(String error);
    }
    
    public void conductLottery(String eventId, int numberOfSlots, LotteryCallback callback) {
        Log.d(TAG, "Starting lottery for event: " + eventId + " with " + numberOfSlots + " slots");
        
        // Get all waiting list entries for the event
        databaseService.getWaitingListForEvent(eventId, new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    List<WaitingListEntry> waitingList = new ArrayList<>();
                    for (DocumentSnapshot document : task.getResult()) {
                        WaitingListEntry entry = document.toObject(WaitingListEntry.class);
                        if (entry != null && entry.getLotteryStatus() == WaitingListEntry.LotteryStatus.WAITING) {
                            waitingList.add(entry);
                        }
                    }
                    
                    if (waitingList.isEmpty()) {
                        callback.onFailure("No eligible participants in waiting list");
                        return;
                    }
                    
                    // Conduct the lottery
                    List<String> selectedUserIds = selectRandomParticipants(waitingList, numberOfSlots);
                    
                    // Update selected participants
                    updateSelectedParticipants(eventId, selectedUserIds, waitingList, callback);
                    
                } else {
                    Log.e(TAG, "Failed to get waiting list", task.getException());
                    callback.onFailure("Failed to retrieve waiting list");
                }
            }
        });
    }
    
    private List<String> selectRandomParticipants(List<WaitingListEntry> waitingList, int numberOfSlots) {
        List<String> selectedUserIds = new ArrayList<>();
        
        // Shuffle the waiting list to ensure randomness
        List<WaitingListEntry> shuffledList = new ArrayList<>(waitingList);
        Collections.shuffle(shuffledList, new Random());
        
        // Select the required number of participants
        int slotsToFill = Math.min(numberOfSlots, shuffledList.size());
        for (int i = 0; i < slotsToFill; i++) {
            selectedUserIds.add(shuffledList.get(i).getUserId());
        }
        
        Log.d(TAG, "Selected " + selectedUserIds.size() + " participants from " + waitingList.size() + " total applicants");
        return selectedUserIds;
    }
    
    private void updateSelectedParticipants(String eventId, List<String> selectedUserIds, 
                                         List<WaitingListEntry> waitingList, LotteryCallback callback) {
        int totalUpdates = selectedUserIds.size() + waitingList.size();
        
        // Update selected participants
        AtomicInteger updateCount = new AtomicInteger(0);
        for (String userId : selectedUserIds) {
            WaitingListEntry entry = findEntryByUserId(waitingList, userId);
            if (entry != null) {
                entry.setLotteryStatus(WaitingListEntry.LotteryStatus.SELECTED);
                databaseService.updateWaitingListEntry(entry, task -> {
                    int currentCount = updateCount.incrementAndGet();
                    if (currentCount == totalUpdates) {
                        sendLotteryNotifications(eventId, selectedUserIds, waitingList);
                        callback.onSuccess(selectedUserIds);
                    }
                });
            }
        }
        
        // Update non-selected participants
        for (WaitingListEntry entry : waitingList) {
            if (!selectedUserIds.contains(entry.getUserId())) {
                entry.setLotteryStatus(WaitingListEntry.LotteryStatus.NOT_SELECTED);
                databaseService.updateWaitingListEntry(entry, task -> {
                    int currentCount = updateCount.incrementAndGet();
                    if (currentCount == totalUpdates) {
                        sendLotteryNotifications(eventId, selectedUserIds, waitingList);
                        callback.onSuccess(selectedUserIds);
                    }
                });
            }
        }
    }
    
    private WaitingListEntry findEntryByUserId(List<WaitingListEntry> waitingList, String userId) {
        for (WaitingListEntry entry : waitingList) {
            if (entry.getUserId().equals(userId)) {
                return entry;
            }
        }
        return null;
    }
    
    private void sendLotteryNotifications(String eventId, List<String> selectedUserIds, 
                                        List<WaitingListEntry> waitingList) {
        // Send notifications to selected participants
        for (String userId : selectedUserIds) {
            Notification notification = new Notification(
                    generateNotificationId(),
                    userId,
                    eventId,
                    "Congratulations! You've been selected!",
                    "You have been selected to participate in the event. Please confirm your attendance.",
                    Notification.NotificationType.LOTTERY_SELECTED
            );
            notification.setActionRequired("ACCEPT_DECLINE");
            notificationService.sendNotification(notification, null);
        }
        
        // Send notifications to non-selected participants
        for (WaitingListEntry entry : waitingList) {
            if (!selectedUserIds.contains(entry.getUserId())) {
                Notification notification = new Notification(
                        generateNotificationId(),
                        entry.getUserId(),
                        eventId,
                        "Lottery Results",
                        "Unfortunately, you were not selected for this event. You may still have a chance if someone declines.",
                        Notification.NotificationType.LOTTERY_NOT_SELECTED
                );
                notificationService.sendNotification(notification, null);
            }
        }
    }
    
    public void handleParticipantResponse(String entryId, boolean accepted, LotteryCallback callback) {
        databaseService.getWaitingListEntry(entryId, task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                WaitingListEntry entry = task.getResult().toObject(WaitingListEntry.class);
                if (entry != null) {
                    entry.setResponded(true);
                    entry.setAccepted(accepted);
                    entry.setResponseReceivedAt(new Date());
                    
                    if (accepted) {
                        entry.setLotteryStatus(WaitingListEntry.LotteryStatus.CONFIRMED);
                    } else {
                        entry.setLotteryStatus(WaitingListEntry.LotteryStatus.DECLINED);
                        // Find a replacement from the waiting list
                        findReplacementParticipant(entry.getEventId(), callback);
                    }
                    
                    databaseService.updateWaitingListEntry(entry, task1 -> {
                        if (task1.isSuccessful()) {
                            callback.onSuccess(new ArrayList<>());
                        } else {
                            callback.onFailure("Failed to update participant response");
                        }
                    });
                }
            } else {
                callback.onFailure("Failed to find waiting list entry");
            }
        });
    }
    
    private void findReplacementParticipant(String eventId, LotteryCallback callback) {
        databaseService.getWaitingListForEvent(eventId, task -> {
            if (task.isSuccessful()) {
                List<WaitingListEntry> waitingList = new ArrayList<>();
                for (DocumentSnapshot document : task.getResult()) {
                    WaitingListEntry entry = document.toObject(WaitingListEntry.class);
                    if (entry != null && entry.getLotteryStatus() == WaitingListEntry.LotteryStatus.NOT_SELECTED) {
                        waitingList.add(entry);
                    }
                }
                
                if (!waitingList.isEmpty()) {
                    // Select a random replacement
                    Collections.shuffle(waitingList);
                    WaitingListEntry replacement = waitingList.get(0);
                    replacement.setLotteryStatus(WaitingListEntry.LotteryStatus.SELECTED);
                    
                    databaseService.updateWaitingListEntry(replacement, task1 -> {
                        if (task1.isSuccessful()) {
                            // Send notification to replacement
                            Notification notification = new Notification(
                                    generateNotificationId(),
                                    replacement.getUserId(),
                                    eventId,
                                    "You've been selected as a replacement!",
                                    "A spot has opened up and you've been selected to participate. Please confirm your attendance.",
                                    Notification.NotificationType.LOTTERY_SELECTED
                            );
                            notification.setActionRequired("ACCEPT_DECLINE");
                            notificationService.sendNotification(notification, null);
                            
                            callback.onSuccess(new ArrayList<>());
                        } else {
                            callback.onFailure("Failed to select replacement participant");
                        }
                    });
                } else {
                    callback.onSuccess(new ArrayList<>());
                }
            } else {
                callback.onFailure("Failed to find replacement participant");
            }
        });
    }
    
    private String generateNotificationId() {
        return "notification_" + System.currentTimeMillis() + "_" + new Random().nextInt(1000);
    }
}
