package com.example.zadatak2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;

import com.example.zadatak2.models.User;
import com.example.zadatak2.repositories.UserRepository;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        userRepository = new UserRepository(this); // Initialize your user repo
    }

    public void attemptLogin(View view) {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if user exists and password matches
        boolean isValidUser = userRepository.validateUser(email, password);

        if (isValidUser) {
            // Pronađi korisnika po email-u
            User user = userRepository.findUserByEmail(email);
            // Sačuvaj podatke u SharedPreferences
            SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("logged_in_email", email);
            editor.putString("logged_in_role", user.getRole());
            editor.apply();

            // Credentials are correct, go to Home
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Optional: finish login activity
        } else {
            // Credentials are incorrect
            Toast.makeText(this, "Email or password is incorrect", Toast.LENGTH_SHORT).show();
        }
    }

    public void launchRegisterScreen(View view) {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }
}
