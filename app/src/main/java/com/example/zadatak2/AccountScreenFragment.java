package com.example.zadatak2;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.zadatak2.data.DataProvider;
import com.example.zadatak2.models.Note;
import com.example.zadatak2.models.User;
import com.example.zadatak2.repositories.NoteRepository;
import com.example.zadatak2.repositories.ProductRepository;
import com.example.zadatak2.repositories.UserRepository;

import java.util.List;

public class AccountScreenFragment extends Fragment {
    private User user;
    Button viewNotesButton;
    private NoteRepository noteRepository;

    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String KEY_EMAIL = "logged_in_email";
    private TextView userFullName, userBirthYear, userEmail;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account_screen, container, false);
        noteRepository = new NoteRepository(getContext());
        userFullName = view.findViewById(R.id.userFullName);
        userBirthYear = view.findViewById(R.id.userBirthYear);
        userEmail = view.findViewById(R.id.userEmail);
        viewNotesButton = view.findViewById(R.id.viewNotesButton);

        loadUserFromSharedPrefs();

        if (user != null && user.getId() != null) {
            viewNotesButton.setOnClickListener(v -> showUserNotesDialog(user.getId()));
        } else {
            viewNotesButton.setEnabled(false);
            userFullName.setText("User not found");
            userEmail.setText("");
            userBirthYear.setText("");
        }

        showUserData();

        return view;
    }


    private void loadUserFromSharedPrefs() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String email = prefs.getString(KEY_EMAIL, null);

        if (email != null) {
            UserRepository userRepository = new UserRepository(requireContext());
            user = userRepository.findUserByEmail(email);

            if (user != null) {
                Log.d("AccountScreenFragment", "Loaded user: " + user.getEmail() + ", id=" + user.getId());
            } else {
                Log.d("AccountScreenFragment", "No user found with email: " + email);
            }
        }
    }

    private void showUserNotesDialog(int userId) {

        // Fetch notes for this user
        List<Note> userNotes = noteRepository.findNotesByUserId(userId); // implement this in repository

        // Create dialog
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_notes_list);

        ListView notesListView = dialog.findViewById(R.id.notesListView);
        ArrayAdapter<Note> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_list_item_1, userNotes);
        notesListView.setAdapter(adapter);

        dialog.show();
    }

    private void showUserData() {
        userFullName.setText(user.getFirstName() + " " + user.getLastName());
        userEmail.setText("Email: " + user.getEmail());
        userBirthYear.setText("Birth Year: " + user.getBirthYear());
    }
}
