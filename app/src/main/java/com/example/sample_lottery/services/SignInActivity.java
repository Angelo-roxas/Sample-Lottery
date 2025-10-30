package com.example.sample_lottery.services;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sample_lottery.MainActivity;
import com.example.sample_lottery.models.User;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sample_lottery.MainActivity;
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;

public class SignInActivity extends AppCompatActivity {
    private EditText emailField, passwordField;
    private Button signInButton;
    private TextView signUpRedirectText, continueAsGuestText;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        authService = new AuthService();

        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        signInButton = findViewById(R.id.signInButton);
        signUpRedirectText = findViewById(R.id.signUpRedirectText);
        continueAsGuestText = findViewById(R.id.continueAsGuestText);

        signInButton.setOnClickListener(v -> attemptSignIn());
        signUpRedirectText.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class))
        );
        continueAsGuestText.setOnClickListener(v -> signInAnonymously());
    }

    private void attemptSignIn() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        signInButton.setEnabled(false);
        signInButton.setText("Signing in...");

        authService.signInWithEmail(email, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(SignInActivity.this, "Welcome back, " + user.getName(), Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignInActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onFailure(String error) {
                signInButton.setEnabled(true);
                signInButton.setText("Sign In");
                Toast.makeText(SignInActivity.this, "Sign-in failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void signInAnonymously() {
        continueAsGuestText.setEnabled(false);
        continueAsGuestText.setText("Signing in as guest...");

        authService.signInAnonymously(new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(SignInActivity.this, "Signed in as Guest", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignInActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onFailure(String error) {
                continueAsGuestText.setEnabled(true);
                continueAsGuestText.setText("Continue as Guest");
                Toast.makeText(SignInActivity.this, "Guest sign-in failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
