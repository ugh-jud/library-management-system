package com.example.demoproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class RemoveBookActivity extends AppCompatActivity {

    AutoCompleteTextView bookName;
    EditText authorName;   // changed from AutoCompleteTextView
    Button removeBookBtn;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remove_book);

        bookName = findViewById(R.id.etBookName);
        authorName = findViewById(R.id.etAuthorName);
        removeBookBtn = findViewById(R.id.btnRemoveBook);
        dbHelper = new DBHelper(this);

        // ✅ Load all book names from DB for suggestions
        List<String> bookList = dbHelper.getAllBookNames();
        ArrayAdapter<String> bookAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                bookList
        );
        bookName.setAdapter(bookAdapter);

        // ✅ When user selects a book, fetch author from DB and fill it
        bookName.setOnItemClickListener((parent, view, position, id) -> {
            String selectedBook = parent.getItemAtPosition(position).toString();
            String fetchedAuthor = dbHelper.getAuthorByBookName(selectedBook);

            if (fetchedAuthor != null) {
                authorName.setText(fetchedAuthor);
            } else {
                authorName.setText("");
            }
        });

        // ✅ Remove book button
        removeBookBtn.setOnClickListener(v -> {
            String book = bookName.getText().toString().trim();
            String author = authorName.getText().toString().trim();

            if (book.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Please select a valid book", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean deleted = dbHelper.deleteBook(book, author);
            if (deleted) {
                Toast.makeText(this, "Book removed successfully", Toast.LENGTH_SHORT).show();

                // Send removed book name back
                Intent resultIntent = new Intent();
                resultIntent.putExtra("removedBookTitle", book);
                setResult(RESULT_OK, resultIntent);

                finish();
            } else {
                Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Back button
        ImageView backBtn = findViewById(R.id.newCenterIcon);
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(RemoveBookActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
