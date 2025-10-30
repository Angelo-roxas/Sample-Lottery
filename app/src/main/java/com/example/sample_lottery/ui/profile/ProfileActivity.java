package com.example.sample_lottery.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sample_lottery.R;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;

public class ProfileActivity extends AppCompatActivity {
    private static final String TAG = "ProfileActivity";
    
    private TextView emailText;
    private EditText nameEditText;
    private EditText phoneEditText;
    private RadioGroup roleRadioGroup;
    private RadioButton entrantRadioButton;
    private RadioButton organizerRadioButton;
    private RadioButton adminRadioButton;
    private Button updateButton;
    private Button deleteAccountButton;
    private ProgressBar progressBar;
    
    private User currentUser;
    private AuthService authService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        initializeViews();
        initializeServices();
        loadUserProfile();
    }
    
    private void initializeViews() {
        emailText = findViewById(R.id.emailText);
        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        entrantRadioButton = findViewById(R.id.entrantRadioButton);
        organizerRadioButton = findViewById(R.id.organizerRadioButton);
        adminRadioButton = findViewById(R.id.adminRadioButton);
        updateButton = findViewById(R.id.updateButton);
        deleteAccountButton = findViewById(R.id.deleteAccountButton);
        progressBar = findViewById(R.id.progressBar);
        
        updateButton.setOnClickListener(v -> updateProfile());
        deleteAccountButton.setOnClickListener(v -> deleteAccount());
    }
    
    private void initializeServices() {
        authService = new AuthService();
        
        if (!authService.isUserLoggedIn()) {
            Toast.makeText(this, "Please sign in to view profile", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
    }
    
    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);
        
        authService.getUserProfile(authService.getCurrentUser().getUid(), new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                updateUI();
                progressBar.setVisibility(View.GONE);
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ProfileActivity.this, "Failed to load profile: " + error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }
    
    private void updateUI() {
        if (currentUser != null) {
            emailText.setText(currentUser.getEmail());
            nameEditText.setText(currentUser.getName());
            phoneEditText.setText(currentUser.getPhoneNumber());
            
            // Set role radio button
            switch (currentUser.getRole()) {
                case ENTRANT:
                    entrantRadioButton.setChecked(true);
                    break;
                case ORGANIZER:
                    organizerRadioButton.setChecked(true);
                    break;
                case ADMIN:
                    adminRadioButton.setChecked(true);
                    break;
            }
            
            // Disable role change for non-admin users
            if (currentUser.getRole() != User.UserRole.ADMIN) {
                entrantRadioButton.setEnabled(false);
                organizerRadioButton.setEnabled(false);
                adminRadioButton.setEnabled(false);
            }
        }
    }
    
    private void updateProfile() {
        if (!validateInput()) {
            return;
        }
        
        progressBar.setVisibility(View.VISIBLE);
        updateButton.setEnabled(false);
        
        // Update user data
        currentUser.setName(nameEditText.getText().toString().trim());
        currentUser.setPhoneNumber(phoneEditText.getText().toString().trim());
        
        // Update role if admin
        if (currentUser.getRole() == User.UserRole.ADMIN) {
            int selectedRoleId = roleRadioGroup.getCheckedRadioButtonId();
            if (selectedRoleId == R.id.entrantRadioButton) {
                currentUser.setRole(User.UserRole.ENTRANT);
            } else if (selectedRoleId == R.id.organizerRadioButton) {
                currentUser.setRole(User.UserRole.ORGANIZER);
            } else if (selectedRoleId == R.id.adminRadioButton) {
                currentUser.setRole(User.UserRole.ADMIN);
            }
        }
        
        authService.updateUserProfile(currentUser, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
                updateButton.setEnabled(true);
            }
            
            @Override
            public void onFailure(String error) {
                Toast.makeText(ProfileActivity.this, "Failed to update profile: " + error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
                updateButton.setEnabled(true);
            }
        });
    }
    
    private void deleteAccount() {
        // TODO: Implement account deletion
        Toast.makeText(this, "Account deletion will be implemented", Toast.LENGTH_LONG).show();
    }
    
    private boolean validateInput() {
        if (TextUtils.isEmpty(nameEditText.getText())) {
            nameEditText.setError("Name is required");
            return false;
        }
        
        String phoneNumber = phoneEditText.getText().toString().trim();
        if (!TextUtils.isEmpty(phoneNumber) && !isValidPhoneNumber(phoneNumber)) {
            phoneEditText.setError("Invalid phone number format");
            return false;
        }
        
        return true;
    }
    
    private boolean isValidPhoneNumber(String phoneNumber) {
        // Simple phone number validation
        return phoneNumber.matches("^\\+?[1-9]\\d{1,14}$");
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile data when returning to this activity
        if (authService.isUserLoggedIn() && currentUser != null) {
            loadUserProfile();
        }
    }
}


