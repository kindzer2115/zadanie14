package com.example.lekcja14;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText titleInput, noteInput, deleteIdInput, updateIdInput, updateNoteInput;
    private EditText contactNameInput, contactPhoneInput;
    private TextView notesDisplay;
    private Button saveButton, deleteButton, updateButton, saveContactButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        titleInput = findViewById(R.id.titleInput);
        noteInput = findViewById(R.id.noteInput);
        deleteIdInput = findViewById(R.id.deleteIdInput);
        updateIdInput = findViewById(R.id.updateIdInput);
        updateNoteInput = findViewById(R.id.updateNoteInput);
        contactNameInput = findViewById(R.id.contactNameInput);
        contactPhoneInput = findViewById(R.id.contactPhoneInput);
        notesDisplay = findViewById(R.id.notesDisplay);

        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);
        updateButton = findViewById(R.id.updateButton);
        saveContactButton = findViewById(R.id.saveContactButton);

        saveButton.setOnClickListener(v -> addNote());
        deleteButton.setOnClickListener(v -> deleteNote());
        updateButton.setOnClickListener(v -> updateNote());
        saveContactButton.setOnClickListener(v -> addContact());

        loadNotes();
    }

    //  ZADANIE 1: Dodanie notatki z tytułem
    private void addNote() {
        String title = titleInput.getText().toString();
        String noteText = noteInput.getText().toString();

        if (noteText.isEmpty()) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TITLE, title);
        values.put(DatabaseHelper.COLUMN_NOTE, noteText);
        db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        db.close();

        titleInput.setText("");
        noteInput.setText("");
        loadNotes();
    }

    //  ZADANIE 3: Usuwanie notatki
    private void deleteNote() {
        String id = deleteIdInput.getText().toString();
        if (id.isEmpty()) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_NOTES, DatabaseHelper.COLUMN_ID + " = ?", new String[]{id});
        db.close();

        deleteIdInput.setText("");
        loadNotes();
    }

    //  ZADANIE 4: Aktualizacja notatki
    private void updateNote() {
        String id = updateIdInput.getText().toString();
        String newContent = updateNoteInput.getText().toString();
        if (id.isEmpty() || newContent.isEmpty()) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOTE, newContent);

        db.update(DatabaseHelper.TABLE_NOTES, values, DatabaseHelper.COLUMN_ID + " = ?", new String[]{id});
        db.close();

        updateIdInput.setText("");
        updateNoteInput.setText("");
        loadNotes();
    }

    //  ZADANIE 2: Dodawanie kontaktu
    private void addContact() {
        String name = contactNameInput.getText().toString();
        String phone = contactPhoneInput.getText().toString();
        if (name.isEmpty() || phone.isEmpty()) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, name);
        values.put(DatabaseHelper.COLUMN_PHONE, phone);
        db.insert(DatabaseHelper.TABLE_CONTACTS, null, values);
        db.close();

        contactNameInput.setText("");
        contactPhoneInput.setText("");
        loadNotes(); // pokaże notatki (nie kontakty)
    }

    // Wyświetlanie notatek
    private void loadNotes() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_TITLE, DatabaseHelper.COLUMN_NOTE};

        Cursor cursor = db.query(DatabaseHelper.TABLE_NOTES, projection, null, null, null, null, null);
        StringBuilder notes = new StringBuilder();

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
            String note = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE));
            notes.append(id).append(". ").append(title).append(": ").append(note).append("\n");
        }

        cursor.close();
        db.close();
        notesDisplay.setText(notes.toString());
    }
}