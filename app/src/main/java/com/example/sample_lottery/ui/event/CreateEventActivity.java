package com.example.sample_lottery.ui.event;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.Event;
import com.example.sample_lottery.models.QRCodeData;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;
import com.example.sample_lottery.services.DatabaseService;
import com.example.sample_lottery.services.QRCodeService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.Calendar;
import java.util.Date;

public class CreateEventActivity extends AppCompatActivity {
    private static final String TAG = "CreateEventActivity";
    private static final int PICK_IMAGE_REQUEST = 1003;
    
    private EditText titleEditText;
    private EditText descriptionEditText;
    private EditText locationEditText;
    private EditText priceEditText;
    private EditText maxAttendeesEditText;
    private EditText maxWaitingListEditText;
    private Button eventStartDateButton;
    private Button eventEndDateButton;
    private Button registrationStartDateButton;
    private Button registrationEndDateButton;
    private CheckBox geolocationCheckBox;
    private ImageView posterImageView;
    private Button selectImageButton;
    private Button createEventButton;
    private ProgressBar progressBar;
    
    private Date eventStartDate;
    private Date eventEndDate;
    private Date registrationStartDate;
    private Date registrationEndDate;
    private Uri selectedImageUri;
    
    private User currentUser;
    private DatabaseService databaseService;
    private AuthService authService;
    private QRCodeService qrCodeService;
    private StorageReference storageRef;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);
        
        initializeViews();
        initializeServices();
    }
    
    private void initializeViews() {
        titleEditText = findViewById(R.id.titleEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        locationEditText = findViewById(R.id.locationEditText);
        priceEditText = findViewById(R.id.priceEditText);
        maxAttendeesEditText = findViewById(R.id.maxAttendeesEditText);
        maxWaitingListEditText = findViewById(R.id.maxWaitingListEditText);
        eventStartDateButton = findViewById(R.id.eventStartDateButton);
        eventEndDateButton = findViewById(R.id.eventEndDateButton);
        registrationStartDateButton = findViewById(R.id.registrationStartDateButton);
        registrationEndDateButton = findViewById(R.id.registrationEndDateButton);
        geolocationCheckBox = findViewById(R.id.geolocationCheckBox);
        posterImageView = findViewById(R.id.posterImageView);
        selectImageButton = findViewById(R.id.selectImageButton);
        createEventButton = findViewById(R.id.createEventButton);
        progressBar = findViewById(R.id.progressBar);
        
        // Set click listeners
        eventStartDateButton.setOnClickListener(v -> showDatePicker(eventStartDateButton, true));
        eventEndDateButton.setOnClickListener(v -> showDatePicker(eventEndDateButton, true));
        registrationStartDateButton.setOnClickListener(v -> showDatePicker(registrationStartDateButton, false));
        registrationEndDateButton.setOnClickListener(v -> showDatePicker(registrationEndDateButton, false));
        selectImageButton.setOnClickListener(v -> selectImage());
        createEventButton.setOnClickListener(v -> createEvent());
        
        storageRef = FirebaseStorage.getInstance().getReference();
    }
    
    private void initializeServices() {
        databaseService = new DatabaseService();
        authService = new AuthService();
        qrCodeService = new QRCodeService();
        
        // Get current user
        if (authService.isUserLoggedIn()) {
            authService.getUserProfile(authService.getCurrentUser().getUid(), new AuthService.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    if (user.getRole() != User.UserRole.ORGANIZER && user.getRole() != User.UserRole.ADMIN) {
                        Toast.makeText(CreateEventActivity.this, "Only organizers can create events", Toast.LENGTH_LONG).show();
                        finish();
                    }
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(CreateEventActivity.this, "Failed to load user profile", Toast.LENGTH_LONG).show();
                    finish();
                }
            });
        } else {
            Toast.makeText(this, "Please sign in to create events", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    
    private void showDatePicker(Button button, boolean includeTime) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    if (includeTime) {
                        showTimePicker(button, selectedYear, selectedMonth, selectedDay);
                    } else {
                        Calendar selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(selectedYear, selectedMonth, selectedDay);
                        Date selectedDate = selectedCalendar.getTime();
                        
                        if (button == registrationStartDateButton) {
                            registrationStartDate = selectedDate;
                        } else if (button == registrationEndDateButton) {
                            registrationEndDate = selectedDate;
                        }
                        
                        button.setText(String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear));
                    }
                }, year, month, day);
        
        datePickerDialog.show();
    }
    
    private void showTimePicker(Button button, int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(year, month, day, selectedHour, selectedMinute);
                    Date selectedDate = selectedCalendar.getTime();
                    
                    if (button == eventStartDateButton) {
                        eventStartDate = selectedDate;
                    } else if (button == eventEndDateButton) {
                        eventEndDate = selectedDate;
                    }
                    
                    button.setText(String.format("%02d/%02d/%04d %02d:%02d", 
                            day, month + 1, year, selectedHour, selectedMinute));
                }, hour, minute, true);
        
        timePickerDialog.show();
    }
    
    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            Glide.with(this)
                    .load(selectedImageUri)
                    .into(posterImageView);
        }
    }
    
    private void createEvent() {
        if (!validateInput()) {
            return;
        }
        
        progressBar.setVisibility(View.VISIBLE);
        createEventButton.setEnabled(false);
        
        String eventId = "event_" + System.currentTimeMillis();
        Event event = new Event(eventId, currentUser.getUserId(), 
                titleEditText.getText().toString().trim(),
                descriptionEditText.getText().toString().trim());
        
        event.setLocation(locationEditText.getText().toString().trim());
        event.setPrice(Double.parseDouble(priceEditText.getText().toString()));
        event.setMaxAttendees(Integer.parseInt(maxAttendeesEditText.getText().toString()));
        
        String maxWaitingListText = maxWaitingListEditText.getText().toString().trim();
        if (!maxWaitingListText.isEmpty()) {
            event.setMaxWaitingListSize(Integer.parseInt(maxWaitingListText));
        }
        
        event.setEventStartDate(eventStartDate);
        event.setEventEndDate(eventEndDate);
        event.setRegistrationStartDate(registrationStartDate);
        event.setRegistrationEndDate(registrationEndDate);
        event.setGeolocationRequired(geolocationCheckBox.isChecked());
        event.setStatus(Event.EventStatus.DRAFT);
        
        // Upload image if selected
        if (selectedImageUri != null) {
            uploadImageAndCreateEvent(event);
        } else {
            createEventInDatabase(event, null);
        }
    }
    
    private void uploadImageAndCreateEvent(Event event) {
        String imageName = "event_" + event.getEventId() + "_poster.jpg";
        StorageReference imageRef = storageRef.child("event_posters/" + imageName);
        
        imageRef.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        event.setPosterImageUrl(uri.toString());
                        createEventInDatabase(event, null);
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to upload image", e);
                    Toast.makeText(this, "Failed to upload image", Toast.LENGTH_LONG).show();
                    createEventInDatabase(event, null);
                });
    }
    
    private void createEventInDatabase(Event event, String imageUrl) {
        if (imageUrl != null) {
            event.setPosterImageUrl(imageUrl);
        }
        
        databaseService.createEvent(event, task -> {
            if (task.isSuccessful()) {
                // Generate QR code for the event
                qrCodeService.generateQRCodeForEvent(event.getEventId(), new QRCodeService.QRCodeCallback() {
                    @Override
                    public void onSuccess(QRCodeData qrCodeData, Bitmap qrCodeBitmap) {
                        event.setQrCodeUrl(qrCodeData.getQrCodeUrl());
                        databaseService.updateEvent(event, task1 -> {
                            progressBar.setVisibility(View.GONE);
                            createEventButton.setEnabled(true);
                            
                            if (task1.isSuccessful()) {
                                Toast.makeText(CreateEventActivity.this, "Event created successfully!", Toast.LENGTH_LONG).show();
                                finish();
                            } else {
                                Toast.makeText(CreateEventActivity.this, "Failed to update event with QR code", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                    
                    @Override
                    public void onFailure(String error) {
                        progressBar.setVisibility(View.GONE);
                        createEventButton.setEnabled(true);
                        Toast.makeText(CreateEventActivity.this, "Failed to generate QR code: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                progressBar.setVisibility(View.GONE);
                createEventButton.setEnabled(true);
                Toast.makeText(this, "Failed to create event", Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private boolean validateInput() {
        if (TextUtils.isEmpty(titleEditText.getText())) {
            titleEditText.setError("Title is required");
            return false;
        }
        
        if (TextUtils.isEmpty(descriptionEditText.getText())) {
            descriptionEditText.setError("Description is required");
            return false;
        }
        
        if (TextUtils.isEmpty(locationEditText.getText())) {
            locationEditText.setError("Location is required");
            return false;
        }
        
        if (TextUtils.isEmpty(priceEditText.getText())) {
            priceEditText.setError("Price is required");
            return false;
        }
        
        try {
            double price = Double.parseDouble(priceEditText.getText().toString());
            if (price < 0) {
                priceEditText.setError("Price must be positive");
                return false;
            }
        } catch (NumberFormatException e) {
            priceEditText.setError("Invalid price format");
            return false;
        }
        
        if (TextUtils.isEmpty(maxAttendeesEditText.getText())) {
            maxAttendeesEditText.setError("Max attendees is required");
            return false;
        }
        
        try {
            int maxAttendees = Integer.parseInt(maxAttendeesEditText.getText().toString());
            if (maxAttendees <= 0) {
                maxAttendeesEditText.setError("Max attendees must be positive");
                return false;
            }
        } catch (NumberFormatException e) {
            maxAttendeesEditText.setError("Invalid number format");
            return false;
        }
        
        if (eventStartDate == null) {
            Toast.makeText(this, "Please select event start date", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (eventEndDate == null) {
            Toast.makeText(this, "Please select event end date", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (registrationStartDate == null) {
            Toast.makeText(this, "Please select registration start date", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (registrationEndDate == null) {
            Toast.makeText(this, "Please select registration end date", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (registrationStartDate.after(registrationEndDate)) {
            Toast.makeText(this, "Registration start date must be before end date", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (registrationEndDate.after(eventStartDate)) {
            Toast.makeText(this, "Registration must end before event starts", Toast.LENGTH_LONG).show();
            return false;
        }
        
        return true;
    }
}
