package com.example.demoproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    SearchView searchView;
    GridView gridView;
    TextView tvFindBook, noResultsText;
    DBHelper dbHelper;
    BookAdapter adapter;
    List<Book> bookList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchView = findViewById(R.id.searchView);
        gridView = findViewById(R.id.gridView);
        tvFindBook = findViewById(R.id.tvFindBook);
        noResultsText = findViewById(R.id.noResultsText);

        dbHelper = new DBHelper(this);
        bookList = new ArrayList<>();
        adapter = new BookAdapter(this, bookList);
        gridView.setAdapter(adapter);

        // ✅ Back button
        ImageView backBtn = findViewById(R.id.newCenterIcon);
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(SearchActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // close search activity
        });

        // Search logic
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchBook(query.trim());
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.trim().isEmpty()) {
                    tvFindBook.setVisibility(TextView.VISIBLE);
                    noResultsText.setVisibility(TextView.GONE);
                    gridView.setVisibility(GridView.GONE);
                    bookList.clear();
                    adapter.notifyDataSetChanged();
                } else {
                    searchBook(newText.trim());
                }
                return true;
            }
        });
    }

    private void searchBook(String name) {
        bookList.clear();

        List<Book> results = dbHelper.searchBooksByName(name);

        if (results != null && !results.isEmpty()) {
            bookList.addAll(results);
            adapter.notifyDataSetChanged();

            tvFindBook.setVisibility(TextView.GONE);
            noResultsText.setVisibility(TextView.GONE);
            gridView.setVisibility(GridView.VISIBLE);
        } else {
            adapter.notifyDataSetChanged();

            tvFindBook.setVisibility(TextView.GONE);
            noResultsText.setText("No such book found");
            noResultsText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            noResultsText.setVisibility(TextView.VISIBLE);
            gridView.setVisibility(GridView.GONE);
        }
    }
}
