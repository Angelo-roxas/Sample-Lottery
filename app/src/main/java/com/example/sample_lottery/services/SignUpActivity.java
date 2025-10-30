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
import com.example.sample_lottery.R;
import com.example.sample_lottery.models.User;
import com.example.sample_lottery.services.AuthService;

public class SignUpActivity extends AppCompatActivity {
    private EditText nameField, emailField, passwordField;
    private Button signUpButton;
    private TextView loginRedirectText;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        authService = new AuthService();

        nameField = findViewById(R.id.nameField);
        emailField = findViewById(R.id.emailField);
        passwordField = findViewById(R.id.passwordField);
        signUpButton = findViewById(R.id.signUpButton);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        signUpButton.setOnClickListener(v -> attemptSignUp());
        loginRedirectText.setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class))
        );
    }

    private void attemptSignUp() {
        String name = nameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        signUpButton.setEnabled(false);
        signUpButton.setText("Creating account...");

        authService.createUserWithEmail(email, password, name, User.UserRole.ENTRANT, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                Toast.makeText(SignUpActivity.this, "Welcome, " + user.getName(), Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignUpActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onFailure(String error) {
                signUpButton.setEnabled(true);
                signUpButton.setText("Sign Up");
                Toast.makeText(SignUpActivity.this, "Sign-up failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
