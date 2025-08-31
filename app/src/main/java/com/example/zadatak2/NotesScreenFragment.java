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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.zadatak2.models.Note;
import com.example.zadatak2.models.User;
import com.example.zadatak2.repositories.NoteRepository;
import com.example.zadatak2.repositories.UserRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesScreenFragment extends Fragment {

    private List<Note> noteList;
    private List<Note> filteredList;
    private ArrayAdapter<Note> adapter;
    private ListView listView;
    private CheckBox filterCheckbox;
    private NoteRepository noteRepository;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final String KEY_EMAIL = "logged_in_email";
    private static final String PREFS_NAME = "MyAppPrefs";
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notes_screen, container, false);

        noteRepository = new NoteRepository(getContext());

        Button addNoteButton = view.findViewById(R.id.addNoteButton);
        addNoteButton.setOnClickListener(v -> showAddNoteDialog());

        // Load notes from database
        noteList = noteRepository.getAllNotes();
        filteredList = new ArrayList<>(noteList);
        filterCheckbox = view.findViewById(R.id.filterByDateCheckbox);

        filterCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                filterNotes();
            } else {
                // Restore full list without clearing the reference
                filteredList.clear();
                filteredList.addAll(noteList);
            }
            adapter.notifyDataSetChanged();
        });

        listView = view.findViewById(R.id.notesListView);

        // Default ArrayAdapter
        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, filteredList);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view1, position, id) -> {
            Note note = filteredList.get(position);
            Fragment fragment = NoteDetailsFragment.newInstance(note);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void filterNotes() {
        filteredList.clear();

        // Get today's date in yyyy-MM-dd format
        String today = dateFormat.format(new Date());
        Log.d("NotesFilter", "Today's date: " + today);

        for (Note note : noteList) {
            String noteDate = note.getDateCreated();
            Log.d("NotesFilter", "Comparing note date: " + noteDate);
            if (noteDate.equals(today)) {
                filteredList.add(note);
                Log.d("NotesFilter", "Added note: " + note);
            }
        }

        Log.d("NotesFilter", "Filtered list size: " + filteredList.size());
    }

    private void showAddNoteDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_note);

        EditText textEdit = dialog.findViewById(R.id.noteText);
        EditText dateEdit = dialog.findViewById(R.id.noteDateEditText);
        Button saveButton = dialog.findViewById(R.id.saveButton);
        Button cancelButton = dialog.findViewById(R.id.cancelButton);

        // Set default date to today in yyyy-MM-dd format
        Calendar calendar = Calendar.getInstance();
        String defaultDate = dateFormat.format(calendar.getTime());
        dateEdit.setText(defaultDate);

        // Date picker
        dateEdit.setOnClickListener(v -> new android.app.DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);
                    dateEdit.setText(dateFormat.format(selected.getTime()));
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        );

        saveButton.setOnClickListener(v -> {
            String text = textEdit.getText().toString().trim();
            String date = dateEdit.getText().toString().trim();

            if (text.isEmpty()) {
                Toast.makeText(getContext(), "Note text cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String email = prefs.getString(KEY_EMAIL, null);


                UserRepository userRepository = new UserRepository(requireContext());
                User user = userRepository.findUserByEmail(email);


            Note note = noteRepository.addNote(new Note(0, user.getId(), text, date));
            filteredList.add(note);
            noteList.add(note); // also add to full list
            adapter.notifyDataSetChanged();

            dialog.dismiss();
            Toast.makeText(getContext(), "Note added!", Toast.LENGTH_SHORT).show();
        });

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
