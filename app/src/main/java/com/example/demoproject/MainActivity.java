package com.example.demoproject;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.GridView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Color;


import androidx.appcompat.app.AppCompatActivity;


import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    GridView gridView;
    ImageView categoryBtn, addBookBtn, removeBookBtn, searchBtn;
    DBHelper dbHelper;
    String[] categories = {"Comedy", "Horror", "Sci-Fi", "Non-Fiction","Fantasy"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridView = findViewById(R.id.gridViewMain);
        categoryBtn = findViewById(R.id.centerIcon);
        addBookBtn = findViewById(R.id.plusIcon);
        removeBookBtn = findViewById(R.id.minusIcon);
        searchBtn = findViewById(R.id.searchButton); // 🔍 search button

        dbHelper = new DBHelper(this);

        // Load all books for home screen
        loadAllBooks();

        // Category Button click
        categoryBtn.setOnClickListener(v -> showCategoryDialog());

        // Add Book Button click
        addBookBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddBookActivity.class);
            startActivity(intent);
        });

        // Remove Book Button click
        removeBookBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RemoveBookActivity.class);
            startActivity(intent);
        });

        // Search Button click
        searchBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });
    }

    private void loadAllBooks() {
        List<Book> books = dbHelper.getAllBooks();
        BookAdapter adapter = new BookAdapter(this, books);
        gridView.setAdapter(adapter);
    }

    private void showCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Parent layout with background image
        RelativeLayout parentLayout = new RelativeLayout(this);
        parentLayout.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        ));
        parentLayout.setPadding(16, 16, 16, 16);
        parentLayout.setBackgroundResource(R.drawable.smallbg); // your image in drawable

        // ListView for categories
        ListView listView = new ListView(this);
        listView.setLayoutParams(new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        ));
        listView.setDividerHeight(1);

        // Adapter for categories
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                categories
        );
        listView.setAdapter(adapter);

        // Add list to parent layout
        parentLayout.addView(listView);

        // ✅ Do NOT setTitle — it causes the white header
        builder.setView(parentLayout);

        AlertDialog dialog = builder.create();

        // Make dialog background transparent so only your image shows
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        // Handle clicks
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedCategory = categories[position];
            Intent intent = new Intent(MainActivity.this, CategoryActivity.class);
            intent.putExtra("category", selectedCategory);
            startActivity(intent);
            dialog.dismiss();
        });

        dialog.show();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadAllBooks(); // Refresh when coming back from Add/Remove
    }
}
