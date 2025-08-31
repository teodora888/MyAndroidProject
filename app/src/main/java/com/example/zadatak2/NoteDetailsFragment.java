package com.example.zadatak2;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.zadatak2.models.Note;
import com.example.zadatak2.repositories.NoteRepository;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class NoteDetailsFragment extends Fragment {
    private static final String ARG_NOTE_ID = "note_id";
    private static final String ARG_USER_ID = "user_id";
    private static final String ARG_TEXT = "text";
    private static final String ARG_DATE = "dateCreated";

    private NoteRepository noteRepository;
    private int noteId;
    private int userId;
    private String text;
    private String dateCreated;

    private TextView textView;
    private TextView dateView;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public NoteDetailsFragment() { }

    public static NoteDetailsFragment newInstance(Note note) {
        NoteDetailsFragment fragment = new NoteDetailsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_NOTE_ID, note.getId());
        args.putInt(ARG_USER_ID, note.getUserId());
        args.putString(ARG_TEXT, note.getText());
        args.putString(ARG_DATE, note.getDateCreated());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_note_details, container, false);

        noteRepository = new NoteRepository(getContext());

        textView = view.findViewById(R.id.noteText);
        dateView = view.findViewById(R.id.noteDate);
        Button updateButton = view.findViewById(R.id.updateButton);
        Button deleteButton = view.findViewById(R.id.deleteButton);

        if (getArguments() != null) {
            noteId = getArguments().getInt(ARG_NOTE_ID);
            userId = getArguments().getInt(ARG_USER_ID);
            text = getArguments().getString(ARG_TEXT);
            dateCreated = getArguments().getString(ARG_DATE);
        }

        updateUI();

        updateButton.setOnClickListener(v -> showEditDialog());
        deleteButton.setOnClickListener(v -> deleteNote());

        return view;
    }

    private void updateUI() {
        textView.setText(text);
        dateView.setText(dateCreated);
    }

    private void showEditDialog() {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_note);

        EditText textEdit = dialog.findViewById(R.id.noteText);
        EditText dateEdit = dialog.findViewById(R.id.noteDateEditText);
        Button saveButton = dialog.findViewById(R.id.saveButton);
        Button cancelButton = dialog.findViewById(R.id.cancelButton);

        textEdit.setText(text);
        dateEdit.setText(dateCreated);

        dateEdit.setOnClickListener(v -> {
            String[] parts = dateCreated.split("-");
            int year = parts.length > 0 ? Integer.parseInt(parts[0]) : 2025;
            int month = parts.length > 1 ? Integer.parseInt(parts[1]) - 1 : 0;
            int day = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

            new android.app.DatePickerDialog(getContext(),
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(selectedYear, selectedMonth, selectedDay);
                        dateCreated = dateFormat.format(selected.getTime());
                        dateEdit.setText(dateCreated);
                    }, year, month, day).show();
        });

        saveButton.setOnClickListener(v -> {
            text = textEdit.getText().toString().trim();

            Note updatedNote = new Note(noteId, userId, text, dateCreated);
            noteRepository.updateNote(noteId, updatedNote);

            updateUI();
            dialog.dismiss();
            Toast.makeText(getContext(), "Note updated", Toast.LENGTH_SHORT).show();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void deleteNote() {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    noteRepository.deleteNote(noteId);
                    Toast.makeText(getContext(), "Note deleted", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
