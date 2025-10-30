package com.example.sample_lottery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;
import com.example.sample_lottery.services.SignInActivity;
import com.example.sample_lottery.services.SignUpActivity;
import com.example.sample_lottery.ui.admin.AdminPanelActivity;
import com.example.sample_lottery.ui.event.CreateEventActivity;
import com.example.sample_lottery.ui.event.EventListActivity;
import com.example.sample_lottery.ui.profile.ProfileActivity;
import com.example.sample_lottery.ui.scanner.QRScannerActivity;

public class MainActivity extends AppCompatActivity {
    private AuthService authService;
    private User currentUser;
    private TextView welcomeText;
    private Button scanQRButton;
    private Button viewEventsButton;
    private Button createEventButton;
    private Button profileButton;
    private Button adminButton;
    private Button signInButton;
    private Button signUpButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        initializeViews();
        initializeAuth();
    }
    
    private void initializeViews() {
        welcomeText = findViewById(R.id.welcomeText);
        scanQRButton = findViewById(R.id.scanQRButton);
        viewEventsButton = findViewById(R.id.viewEventsButton);
        createEventButton = findViewById(R.id.createEventButton);
        profileButton = findViewById(R.id.profileButton);
        adminButton = findViewById(R.id.adminButton);
        
        // Set click listeners
        scanQRButton.setOnClickListener(v -> startActivity(new Intent(this, QRScannerActivity.class)));
        viewEventsButton.setOnClickListener(v -> startActivity(new Intent(this, EventListActivity.class)));
        createEventButton.setOnClickListener(v -> startActivity(new Intent(this, CreateEventActivity.class)));
        profileButton.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        adminButton.setOnClickListener(v -> startActivity(new Intent(this, AdminPanelActivity.class)));
        signInButton.setOnClickListener(v -> startActivity(new Intent(this, SignInActivity.class)));
        signUpButton.setOnClickListener(v -> startActivity(new Intent(this, SignUpActivity.class)));

    }
    
    private void initializeAuth() {
        authService = new AuthService();
        
        if (authService.isUserLoggedIn()) {
            // User is already logged in, get their profile
            authService.getUserProfile(authService.getCurrentUser().getUid(), new AuthService.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    updateUI();
                }
                
                @Override
                public void onFailure(String error) {
                    Toast.makeText(MainActivity.this, "Failed to load user profile: " + error, Toast.LENGTH_LONG).show();
                    // Sign in anonymously as fallback
                    signInAnonymously();
                }
            });
        } else {
            // Sign in anonymously
            signInAnonymously();
        }
    }
    
    private void signInAnonymously() {
        authService.signInAnonymously(new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                updateUI();
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(MainActivity.this, "Failed to sign in: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void updateUI() {
        if (currentUser != null) {
            welcomeText.setText("Welcome, " + currentUser.getName() + "!");
            
            // Show/hide buttons based on user role
            switch (currentUser.getRole()) {
                case ENTRANT:
                    createEventButton.setVisibility(View.GONE);
                    adminButton.setVisibility(View.GONE);
                    break;
                case ORGANIZER:
                    adminButton.setVisibility(View.GONE);
                    break;
                case ADMIN:
                    // Admin can see everything
                    break;
            }
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data when returning to main activity
        if (authService.isUserLoggedIn() && currentUser != null) {
            authService.getUserProfile(currentUser.getUserId(), new AuthService.AuthCallback() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    updateUI();
                }
                
                @Override
                public void onFailure(String error) {
                    // Keep current user data if refresh fails
                }
            });
        }
    }
}