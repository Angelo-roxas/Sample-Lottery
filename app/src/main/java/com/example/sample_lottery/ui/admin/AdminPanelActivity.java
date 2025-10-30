package com.example.sample_lottery.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sample_lottery.R;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;

public class AdminPanelActivity extends AppCompatActivity {
    private static final String TAG = "AdminPanelActivity";
    
    private Button manageEventsButton;
    private Button manageUsersButton;
    private Button manageImagesButton;
    private Button viewLogsButton;
    private Button removeOrganizersButton;
    
    private User currentUser;
    private AuthService authService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);
        
        initializeViews();
        initializeServices();
        checkAdminAccess();
    }
    
    private void initializeViews() {
        manageEventsButton = findViewById(R.id.manageEventsButton);
        manageUsersButton = findViewById(R.id.manageUsersButton);
        manageImagesButton = findViewById(R.id.manageImagesButton);
        viewLogsButton = findViewById(R.id.viewLogsButton);
        removeOrganizersButton = findViewById(R.id.removeOrganizersButton);
        
        manageEventsButton.setOnClickListener(v -> manageEvents());
        manageUsersButton.setOnClickListener(v -> manageUsers());
        manageImagesButton.setOnClickListener(v -> manageImages());
        viewLogsButton.setOnClickListener(v -> viewLogs());
        removeOrganizersButton.setOnClickListener(v -> removeOrganizers());
    }
    
    private void initializeServices() {
        authService = new AuthService();
        
        if (!authService.isUserLoggedIn()) {
            Toast.makeText(this, "Please sign in to access admin panel", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
    }
    
    private void checkAdminAccess() {
        authService.getUserProfile(authService.getCurrentUser().getUid(), new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                if (user.getRole() != User.UserRole.ADMIN) {
                    Toast.makeText(AdminPanelActivity.this, "Access denied. Admin privileges required.", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(AdminPanelActivity.this, "Failed to verify admin access: " + error, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
    
    private void manageEvents() {
        // TODO: Implement event management
        Toast.makeText(this, "Event management will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private void manageUsers() {
        // TODO: Implement user management
        Toast.makeText(this, "User management will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private void manageImages() {
        // TODO: Implement image management
        Toast.makeText(this, "Image management will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private void viewLogs() {
        // TODO: Implement log viewing
        Toast.makeText(this, "Log viewing will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private void removeOrganizers() {
        // TODO: Implement organizer removal
        Toast.makeText(this, "Organizer removal will be implemented", Toast.LENGTH_LONG).show();
    }
}


