package com.example.zadatak2;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.zadatak2.models.User;
import com.example.zadatak2.repositories.UserRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class NotificationsScreenFragment extends Fragment {

    private static final int STORAGE_PERMISSION_REQUEST_CODE = 100;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 101;

    private EditText inputText, inputNumber;
    private Button dateButton, submitButton, storageButton, cameraButton;
    private TextView dateText, outputText;
    private CheckBox checkBox;
    private Spinner spinner, userSpinner;

    private int selectedYear, selectedMonth, selectedDay;

    private List<User> allUsers;
    private User selectedUser;

    public NotificationsScreenFragment() {
        super(R.layout.fragment_notifications_screen);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupListeners();
        setupUserSpinner();
        setupToastListeners();
    }

    // --- Init Views ---
    private void initViews(View view) {
        inputText = view.findViewById(R.id.inputText);
        inputNumber = view.findViewById(R.id.inputNumber);
        dateButton = view.findViewById(R.id.dateButton);
        dateText = view.findViewById(R.id.dateText);
        checkBox = view.findViewById(R.id.checkBox);
        spinner = view.findViewById(R.id.spinner);
        submitButton = view.findViewById(R.id.submitButton);
        outputText = view.findViewById(R.id.outputText);
        cameraButton = view.findViewById(R.id.cameraButton);
        storageButton = view.findViewById(R.id.storageButton);
        userSpinner = view.findViewById(R.id.userSpinner);
    }

    // --- Setup Listeners ---
    private void setupListeners() {
        cameraButton.setOnClickListener(v -> checkCameraPermission());
        dateButton.setOnClickListener(v -> showDatePicker());
        storageButton.setOnClickListener(v -> checkStoragePermission());
        submitButton.setOnClickListener(v -> collectFormData());
    }

    // --- Setup User Spinner ---
    private void setupUserSpinner() {
        UserRepository userRepository = new UserRepository(requireContext());
        allUsers = userRepository.getAllUsers();

        List<String> userNames = new ArrayList<>();
        for (User u : allUsers) {
            userNames.add(u.getFirstName() + " " + u.getLastName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                userNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        userSpinner.setAdapter(adapter);

        userSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                selectedUser = allUsers.get(position);
                Toast.makeText(requireContext(),
                        "Selected: " + selectedUser.getEmail(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedUser = null;
            }
        });
    }

    // --- Setup Toast Listeners ---
    private void setupToastListeners() {
        inputText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                Toast.makeText(getContext(), "Text changed: " + s, Toast.LENGTH_SHORT).show();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        inputNumber.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                Toast.makeText(getContext(), "Number changed: " + s, Toast.LENGTH_SHORT).show();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                Toast.makeText(getContext(), "Checked: " + isChecked, Toast.LENGTH_SHORT).show());

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Toast.makeText(getContext(), "Spinner selected: " + parent.getItemAtPosition(position), Toast.LENGTH_SHORT).show();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // --- Date Picker ---
    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getContext(),
                (view, year1, month1, dayOfMonth) -> {
                    selectedYear = year1;
                    selectedMonth = month1 + 1; // Month is 0-based
                    selectedDay = dayOfMonth;
                    dateText.setText("Selected date: " + selectedDay + "/" + selectedMonth + "/" + selectedYear);
                    Toast.makeText(getContext(),
                            "Date selected: " + selectedDay + "/" + selectedMonth + "/" + selectedYear,
                            Toast.LENGTH_SHORT).show();
                }, year, month, day
        );
        datePickerDialog.show();
    }

    // --- Permissions ---
    private void checkCameraPermission() {
        String permission = Manifest.permission.CAMERA;
        if (ContextCompat.checkSelfPermission(requireContext(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            showMessage("Access granted", "You can use the camera.");
        } else {
            if (shouldShowRequestPermissionRationale(permission)) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Camera Permission Needed")
                        .setMessage("This app needs access to your camera. Please allow access.")
                        .setPositiveButton("OK", (dialog, which) ->
                                requestPermissions(new String[]{permission}, CAMERA_PERMISSION_REQUEST_CODE))
                        .setNegativeButton("Cancel", (dialog, which) ->
                                showMessage("Access denied", "Access to camera is denied."))
                        .show();
            } else {
                requestPermissions(new String[]{permission}, CAMERA_PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void checkStoragePermission() {
        String permission;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            showMessage("Access granted", "You can read from storage.");
        } else {
            if (shouldShowRequestPermissionRationale(permission)) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Storage Permission Needed")
                        .setMessage("This app needs access to your storage to read files. Please allow access.")
                        .setPositiveButton("OK", (dialog, which) ->
                                requestPermissions(new String[]{permission}, STORAGE_PERMISSION_REQUEST_CODE))
                        .setNegativeButton("Cancel", (dialog, which) ->
                                showMessage("Access denied", "Pristup skladištu nije dozvoljen."))
                        .show();
            } else {
                requestPermissions(new String[]{permission}, STORAGE_PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0) {
            if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showMessage("Access granted", "You can read from storage.");
                } else {
                    showMessage("Access denied", "Pristup skladištu nije dozvoljen.");
                }
            } else if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showMessage("Access granted", "You can use the camera.");
                } else {
                    showMessage("Access denied", "Access to camera is denied.");
                }
            }
        }
    }

    private void showMessage(String title, String message) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // --- Collect Form Data ---
    private void collectFormData() {
        String text = inputText.getText().toString();
        String number = inputNumber.getText().toString();
        boolean checked = checkBox.isChecked();
        String spinnerOption = spinner.getSelectedItem().toString();
        String date = selectedDay + "/" + selectedMonth + "/" + selectedYear;

        String userInfo = (selectedUser != null)
                ? selectedUser.getFirstName() + " (" + selectedUser.getEmail() + ")"
                : "None";

        String output = "Text: " + text +
                "\nNumber: " + number +
                "\nDate: " + date +
                "\nChecked: " + checked +
                "\nSpinner: " + spinnerOption +
                "\nSelected user: " + userInfo;

        outputText.setText(output);
    }
}
