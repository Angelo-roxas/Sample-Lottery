package com.example.sample_lottery.ui.event;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.Event;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.models.WaitingListEntry;
import com.example.sample_lottery.services.AuthService;
import com.example.sample_lottery.services.DatabaseService;
import com.example.sample_lottery.services.ExportService;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailActivity extends AppCompatActivity {
    private static final String TAG = "EventDetailActivity";
    private static final int LOCATION_PERMISSION_REQUEST = 1002;
    
    private String eventId;
    private Event event;
    private User currentUser;
    
    private ImageView posterImage;
    private TextView titleText;
    private TextView descriptionText;
    private TextView dateText;
    private TextView locationText;
    private TextView priceText;
    private TextView statusText;
    private TextView waitingListCountText;
    private Button joinWaitingListButton;
    private Button conductLotteryButton;
    private Button exportButton;
    private ProgressBar progressBar;
    
    private DatabaseService databaseService;
    private AuthService authService;
    // private QRCodeService qrCodeService;
    private ExportService exportService;
    private FusedLocationProviderClient fusedLocationClient;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);
        
        eventId = getIntent().getStringExtra("eventId");
        if (eventId == null) {
            Toast.makeText(this, "Event ID not provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        initializeViews();
        initializeServices();
        loadEventDetails();
    }
    
    private void initializeViews() {
        posterImage = findViewById(R.id.posterImage);
        titleText = findViewById(R.id.titleText);
        descriptionText = findViewById(R.id.descriptionText);
        dateText = findViewById(R.id.dateText);
        locationText = findViewById(R.id.locationText);
        priceText = findViewById(R.id.priceText);
        statusText = findViewById(R.id.statusText);
        waitingListCountText = findViewById(R.id.waitingListCountText);
        joinWaitingListButton = findViewById(R.id.joinWaitingListButton);
        conductLotteryButton = findViewById(R.id.conductLotteryButton);
        exportButton = findViewById(R.id.exportButton);
        progressBar = findViewById(R.id.progressBar);
        
        joinWaitingListButton.setOnClickListener(v -> joinWaitingList());
        conductLotteryButton.setOnClickListener(v -> conductLottery());
        exportButton.setOnClickListener(v -> exportAttendeeList());
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }
    
    private void initializeServices() {
        databaseService = new DatabaseService();
        authService = new AuthService();
        // qrCodeService = new QRCodeService();
        exportService = new ExportService();
        
        // Get current user
        if (authService.isUserLoggedIn()) {
            authService.getUserProfile(authService.getCurrentUser().getUid(), new AuthService.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    updateUI();
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(EventDetailActivity.this, "Failed to load user profile", Toast.LENGTH_LONG).show();
                }
            });
        }
    }
    
    private void loadEventDetails() {
        progressBar.setVisibility(View.VISIBLE);
        
        databaseService.getEvent(eventId, new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(Task<DocumentSnapshot> task) {
                progressBar.setVisibility(View.GONE);
                
                if (task.isSuccessful() && task.getResult().exists()) {
                    event = task.getResult().toObject(Event.class);
                    if (event != null) {
                        event.setEventId(task.getResult().getId());
                        updateEventDisplay();
                        loadWaitingListCount();
                    }
                } else {
                    Toast.makeText(EventDetailActivity.this, "Event not found", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
        });
    }
    
    private void updateEventDisplay() {
        titleText.setText(event.getTitle());
        descriptionText.setText(event.getDescription());
        
        // Format date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());
        if (event.getEventStartDate() != null) {
            dateText.setText(dateFormat.format(event.getEventStartDate()));
        } else {
            dateText.setText("Date TBD");
        }
        
        locationText.setText(event.getLocation() != null ? event.getLocation() : "Location TBD");
        priceText.setText(String.format("$%.2f", event.getPrice()));
        
        // Set status
        switch (event.getStatus()) {
            case DRAFT:
                statusText.setText("Draft");
                statusText.setTextColor(getColor(android.R.color.darker_gray));
                break;
            case OPEN_FOR_REGISTRATION:
                statusText.setText("Open for Registration");
                statusText.setTextColor(getColor(R.color.success_color));
                break;
            case REGISTRATION_CLOSED:
                statusText.setText("Registration Closed");
                statusText.setTextColor(getColor(R.color.warning_color));
                break;
            case LOTTERY_COMPLETED:
                statusText.setText("Lottery Completed");
                statusText.setTextColor(getColor(R.color.info_color));
                break;
            case EVENT_COMPLETED:
                statusText.setText("Event Completed");
                statusText.setTextColor(getColor(android.R.color.darker_gray));
                break;
            case CANCELLED:
                statusText.setText("Cancelled");
                statusText.setTextColor(getColor(R.color.error_color));
                break;
        }
        
        // Load poster image
        if (event.getPosterImageUrl() != null && !event.getPosterImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(event.getPosterImageUrl())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(posterImage);
        }
    }
    
    private void loadWaitingListCount() {
        databaseService.getWaitingListForEvent(eventId, new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    int count = task.getResult().size();
                    waitingListCountText.setText("Waiting List: " + count + " people");
                }
            }
        });
    }
    
    private void updateUI() {
        if (currentUser != null && event != null) {
            // Show/hide buttons based on user role and event status
            switch (currentUser.getRole()) {
                case ENTRANT:
                    joinWaitingListButton.setVisibility(View.VISIBLE);
                    conductLotteryButton.setVisibility(View.GONE);
                    exportButton.setVisibility(View.GONE);
                    break;
                case ORGANIZER:
                    if (event.getOrganizerId().equals(currentUser.getUserId())) {
                        joinWaitingListButton.setVisibility(View.GONE);
                        conductLotteryButton.setVisibility(View.VISIBLE);
                        exportButton.setVisibility(View.VISIBLE);
                    } else {
                        joinWaitingListButton.setVisibility(View.VISIBLE);
                        conductLotteryButton.setVisibility(View.GONE);
                        exportButton.setVisibility(View.GONE);
                    }
                    break;
                case ADMIN:
                    joinWaitingListButton.setVisibility(View.GONE);
                    conductLotteryButton.setVisibility(View.VISIBLE);
                    exportButton.setVisibility(View.VISIBLE);
                    break;
            }
        }
    }
    
    private void joinWaitingList() {
        if (currentUser == null) {
            Toast.makeText(this, "Please sign in to join the waiting list", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (event.getStatus() != Event.EventStatus.OPEN_FOR_REGISTRATION) {
            Toast.makeText(this, "Registration is not currently open for this event", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Check if geolocation is required
        if (event.isGeolocationRequired()) {
            checkLocationPermission();
        } else {
            addToWaitingList(null, null);
        }
    }
    
    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 
                    LOCATION_PERMISSION_REQUEST);
        } else {
            getCurrentLocation();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is required for this event", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                addToWaitingList(location.getLatitude(), location.getLongitude());
                            } else {
                                Toast.makeText(EventDetailActivity.this, "Unable to get location", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        }
    }
    
    private void addToWaitingList(Double latitude, Double longitude) {
        String entryId = "entry_" + eventId + "_" + currentUser.getUserId() + "_" + System.currentTimeMillis();
        WaitingListEntry entry = new WaitingListEntry(entryId, eventId, currentUser.getUserId());
        
        if (latitude != null && longitude != null) {
            entry.setLatitude(latitude);
            entry.setLongitude(longitude);
            entry.setGeolocationVerified(true);
        }
        
        databaseService.addToWaitingList(entry, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Successfully joined the waiting list!", Toast.LENGTH_LONG).show();
                loadWaitingListCount();
            } else {
                Toast.makeText(this, "Failed to join waiting list", Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void conductLottery() {
        if (currentUser == null || 
            (currentUser.getRole() != User.UserRole.ORGANIZER && currentUser.getRole() != User.UserRole.ADMIN)) {
            Toast.makeText(this, "You don't have permission to conduct lottery", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (event.getStatus() != Event.EventStatus.REGISTRATION_CLOSED) {
            Toast.makeText(this, "Lottery can only be conducted after registration closes", Toast.LENGTH_LONG).show();
            return;
        }
        
        // TODO: Implement lottery service
        Toast.makeText(this, "Lottery functionality will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private void exportAttendeeList() {
        if (currentUser == null || 
            (currentUser.getRole() != User.UserRole.ORGANIZER && currentUser.getRole() != User.UserRole.ADMIN)) {
            Toast.makeText(this, "You don't have permission to export attendee list", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (event == null) {
            Toast.makeText(this, "Event data not available", Toast.LENGTH_LONG).show();
            return;
        }
        
        progressBar.setVisibility(View.VISIBLE);
        exportButton.setEnabled(false);
        
        exportService.exportEventAttendees(eventId, this, new ExportService.ExportCallback() {
            @Override
            public void onSuccess(String filePath) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    exportButton.setEnabled(true);
                    Toast.makeText(EventDetailActivity.this, 
                            "Attendee list exported successfully!\nFile: " + filePath, 
                            Toast.LENGTH_LONG).show();
                });
            }
            
            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    exportButton.setEnabled(true);
                    Toast.makeText(EventDetailActivity.this, 
                            "Failed to export attendee list: " + error, 
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
