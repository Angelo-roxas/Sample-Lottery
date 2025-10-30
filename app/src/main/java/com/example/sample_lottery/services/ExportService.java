package com.example.sample_lottery.services;

import android.content.Context;
import android.util.Log;

import com.example.sample_lottery.models.Event;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.models.WaitingListEntry;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportService {
    private static final String TAG = "ExportService";
    private DatabaseService databaseService;
    
    public ExportService() {
        databaseService = new DatabaseService();
    }
    
    public interface ExportCallback {
        void onSuccess(String filePath);
        void onFailure(String error);
    }
    
    public void exportEventAttendees(String eventId, Context context, ExportCallback callback) {
        Log.d(TAG, "Starting export for event: " + eventId);
        
        // Get event details
        databaseService.getEvent(eventId, new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(Task<DocumentSnapshot> task) {
                if (task.isSuccessful() && task.getResult().exists()) {
                    Event event = task.getResult().toObject(Event.class);
                    if (event != null) {
                        event.setEventId(task.getResult().getId());
                        exportEventData(event, context, callback);
                    } else {
                        callback.onFailure("Failed to parse event data");
                    }
                } else {
                    callback.onFailure("Event not found");
                }
            }
        });
    }
    
    private void exportEventData(Event event, Context context, ExportCallback callback) {
        // Get confirmed attendees
        databaseService.getWaitingListForEvent(event.getEventId(), new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    List<WaitingListEntry> entries = new ArrayList<>();
                    for (DocumentSnapshot document : task.getResult()) {
                        WaitingListEntry entry = document.toObject(WaitingListEntry.class);
                        if (entry != null) {
                            entry.setEntryId(document.getId());
                            entries.add(entry);
                        }
                    }
                    
                    // Filter confirmed attendees
                    List<WaitingListEntry> confirmedAttendees = new ArrayList<>();
                    for (WaitingListEntry entry : entries) {
                        if (entry.getLotteryStatus() == WaitingListEntry.LotteryStatus.CONFIRMED) {
                            confirmedAttendees.add(entry);
                        }
                    }
                    
                    // Get user details for confirmed attendees
                    getUserDetailsAndExport(event, confirmedAttendees, context, callback);
                } else {
                    callback.onFailure("Failed to get waiting list entries");
                }
            }
        });
    }
    
    private void getUserDetailsAndExport(Event event, List<WaitingListEntry> attendees, 
                                       Context context, ExportCallback callback) {
        if (attendees.isEmpty()) {
            // Create empty CSV
            createCSVFile(event, new ArrayList<>(), context, callback);
            return;
        }
        
        final List<User> users = new ArrayList<>();
        final int[] completedRequests = {0};
        final int totalRequests = attendees.size();
        
        for (WaitingListEntry entry : attendees) {
            databaseService.getUser(entry.getUserId(), new OnCompleteListener<DocumentSnapshot>() {
                @Override
                public void onComplete(Task<DocumentSnapshot> task) {
                    synchronized (users) {
                        if (task.isSuccessful() && task.getResult().exists()) {
                            User user = task.getResult().toObject(User.class);
                            if (user != null) {
                                user.setUserId(task.getResult().getId());
                                users.add(user);
                            }
                        }
                        
                        completedRequests[0]++;
                        if (completedRequests[0] == totalRequests) {
                            createCSVFile(event, users, context, callback);
                        }
                    }
                }
            });
        }
    }
    
    private void createCSVFile(Event event, List<User> attendees, Context context, ExportCallback callback) {
        try {
            // Create filename with timestamp
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = dateFormat.format(new Date());
            String filename = "event_" + event.getEventId() + "_attendees_" + timestamp + ".csv";
            
            // Create file in external storage
            File file = new File(context.getExternalFilesDir(null), filename);
            FileWriter writer = new FileWriter(file);
            
            // Write CSV header
            writer.append("Event Title,Event Date,Attendee Name,Email,Phone Number,Registration Date\n");
            
            // Write event and attendee data
            SimpleDateFormat eventDateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
            String eventDate = event.getEventStartDate() != null ? 
                    eventDateFormat.format(event.getEventStartDate()) : "TBD";
            
            for (User user : attendees) {
                writer.append("\"").append(event.getTitle()).append("\",");
                writer.append("\"").append(eventDate).append("\",");
                writer.append("\"").append(user.getName()).append("\",");
                writer.append("\"").append(user.getEmail()).append("\",");
                writer.append("\"").append(user.getPhoneNumber() != null ? user.getPhoneNumber() : "").append("\",");
                writer.append("\"").append(new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date())).append("\"\n");
            }
            
            writer.flush();
            writer.close();
            
            Log.d(TAG, "CSV file created successfully: " + file.getAbsolutePath());
            callback.onSuccess(file.getAbsolutePath());
            
        } catch (IOException e) {
            Log.e(TAG, "Error creating CSV file", e);
            callback.onFailure("Failed to create CSV file: " + e.getMessage());
        }
    }
    
    public void exportAllEvents(Context context, ExportCallback callback) {
        Log.d(TAG, "Starting export of all events");
        
        databaseService.getAllEvents(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    List<Event> events = new ArrayList<>();
                    for (DocumentSnapshot document : task.getResult()) {
                        Event event = document.toObject(Event.class);
                        if (event != null) {
                            event.setEventId(document.getId());
                            events.add(event);
                        }
                    }
                    
                    createEventsCSVFile(events, context, callback);
                } else {
                    callback.onFailure("Failed to get events");
                }
            }
        });
    }
    
    private void createEventsCSVFile(List<Event> events, Context context, ExportCallback callback) {
        try {
            // Create filename with timestamp
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = dateFormat.format(new Date());
            String filename = "all_events_" + timestamp + ".csv";
            
            // Create file in external storage
            File file = new File(context.getExternalFilesDir(null), filename);
            FileWriter writer = new FileWriter(file);
            
            // Write CSV header
            writer.append("Event ID,Title,Description,Location,Start Date,End Date,Registration Start,Registration End,Max Attendees,Price,Status\n");
            
            // Write event data
            SimpleDateFormat eventDateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
            
            for (Event event : events) {
                writer.append("\"").append(event.getEventId()).append("\",");
                writer.append("\"").append(event.getTitle()).append("\",");
                writer.append("\"").append(event.getDescription()).append("\",");
                writer.append("\"").append(event.getLocation() != null ? event.getLocation() : "").append("\",");
                writer.append("\"").append(event.getEventStartDate() != null ? 
                        eventDateFormat.format(event.getEventStartDate()) : "TBD").append("\",");
                writer.append("\"").append(event.getEventEndDate() != null ? 
                        eventDateFormat.format(event.getEventEndDate()) : "TBD").append("\",");
                writer.append("\"").append(event.getRegistrationStartDate() != null ? 
                        eventDateFormat.format(event.getRegistrationStartDate()) : "TBD").append("\",");
                writer.append("\"").append(event.getRegistrationEndDate() != null ? 
                        eventDateFormat.format(event.getRegistrationEndDate()) : "TBD").append("\",");
                writer.append(String.valueOf(event.getMaxAttendees())).append(",");
                writer.append(String.valueOf(event.getPrice())).append(",");
                writer.append("\"").append(event.getStatus().toString()).append("\"\n");
            }
            
            writer.flush();
            writer.close();
            
            Log.d(TAG, "Events CSV file created successfully: " + file.getAbsolutePath());
            callback.onSuccess(file.getAbsolutePath());
            
        } catch (IOException e) {
            Log.e(TAG, "Error creating events CSV file", e);
            callback.onFailure("Failed to create events CSV file: " + e.getMessage());
        }
    }
}


