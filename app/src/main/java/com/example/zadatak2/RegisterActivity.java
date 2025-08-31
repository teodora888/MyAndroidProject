package com.example.zadatak2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.zadatak2.models.User;
import com.example.zadatak2.repositories.UserRepository;

public class RegisterActivity extends AppCompatActivity {

    private EditText firstNameInput, lastNameInput, birthYearInput, emailInput, passwordInput;
    private Spinner roleSpinner;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Init fields
        firstNameInput = findViewById(R.id.firstNameInput);
        lastNameInput = findViewById(R.id.lastNameInput);
        birthYearInput = findViewById(R.id.birthYearInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        userRepository = new UserRepository(this);

        roleSpinner = findViewById(R.id.roleSpinner);

        // Lista dostupnih rola
        String[] roles = {"Guest", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

    }

    public void registerUser(View view) {
        String firstName = firstNameInput.getText().toString().trim();
        String lastName = lastNameInput.getText().toString().trim();
        String birthYearStr = birthYearInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || birthYearStr.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Provera da li korisnik sa istim email-om već postoji
        User existingUser = userRepository.findUserByEmail(email);
        if (existingUser != null) {
            Toast.makeText(this, "This email is already registered", Toast.LENGTH_SHORT).show();
            return;
        }

        int birthYear = Integer.parseInt(birthYearStr);
        String role = roleSpinner.getSelectedItem().toString();


        User user = userRepository.addUser(new User(firstName, lastName, birthYear, email, password, role));

        if (user.getId() > 0) {
            Toast.makeText(this, "User registered successfully!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Error registering user", Toast.LENGTH_SHORT).show();
        }
    }
}
