package com.example.demoproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class CategoryActivity extends AppCompatActivity {

    GridView gridView;
    DBHelper dbHelper;
    String categoryName;
    BookAdapter adapter;
    List<Book> books;

    // Launcher to handle results from RemoveBookActivity
    ActivityResultLauncher<Intent> removeBookLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String removedBookTitle = result.getData().getStringExtra("removedBookTitle");
                    if (removedBookTitle != null) {
                        // Reload books from DB
                        books.clear();
                        books.addAll(dbHelper.getBooksByGenre(categoryName));
                        adapter.notifyDataSetChanged();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        categoryName = getIntent().getStringExtra("category");

        TextView categoryTitle = findViewById(R.id.quoteContainer);
        categoryTitle.setText(categoryName);

        gridView = findViewById(R.id.bookGrid);
        dbHelper = new DBHelper(this);

        books = dbHelper.getBooksByGenre(categoryName);
        adapter = new BookAdapter(this, books);
        gridView.setAdapter(adapter);

        // ✅ Back button handling
        ImageView backBtn = findViewById(R.id.newCenterIcon);
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
