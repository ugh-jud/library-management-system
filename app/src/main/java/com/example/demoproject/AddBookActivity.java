package com.example.demoproject;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;

public class AddBookActivity extends AppCompatActivity {

    EditText titleInput, authorInput, descInput;
    Spinner genreSpinner;
    ImageView bookImage;
    Button addBookBtn;
    Uri imageUri;
    DBHelper dbHelper;
    TextView addImageText;

    private static final int PICK_IMAGE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        titleInput = findViewById(R.id.etBookName);
        authorInput = findViewById(R.id.etAuthorName);
        descInput = findViewById(R.id.desc);
        genreSpinner = findViewById(R.id.spinnerCategory);
        bookImage = findViewById(R.id.ivClickableImage);
        addBookBtn = findViewById(R.id.btnAddBook);
        addImageText = findViewById(R.id.addImageText);

        ImageView backBtn = findViewById(R.id.newCenterIcon);
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(AddBookActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        dbHelper = new DBHelper(this);

        String[] genres = {"Genre", "Comedy", "Horror", "Sci-Fi", "Non-Fiction", "Fantasy"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, genres);
        genreSpinner.setAdapter(adapter);

        bookImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        });

        addBookBtn.setOnClickListener(v -> saveBook());
    }

    private void saveBook() {
        String title = titleInput.getText().toString().trim();
        String author = authorInput.getText().toString().trim();
        String desc = descInput.getText().toString().trim();
        String genre = genreSpinner.getSelectedItem().toString();

        if (genre.equals("Genre")) {
            Toast.makeText(this, "Click a valid genre", Toast.LENGTH_SHORT).show();
            return;
        }

        if (title.isEmpty() || author.isEmpty() || desc.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Please fill all fields and select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String imagePath = saveImageToInternalStorage(imageUri);
        String imageHash = computeImageHash(imageUri);

        // ✅ Check 1: exact same book (all fields + same image)
        if (dbHelper.exactBookExists(title, author, desc, genre, imageHash)) {
            Toast.makeText(this, "Such book already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Check 2: same image used for a different book
        if (dbHelper.imageExists(imageHash)) {
            Toast.makeText(this, "A book with this same cover already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Check 3: same title used before (regardless of image or author)
        if (dbHelper.titleExists(title)) {
            Toast.makeText(this, "A book with this name already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.insertBook(title, author, desc, genre, imagePath, imageHash);
        Toast.makeText(this, "Book added successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            File file = new File(getFilesDir(), System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private String computeImageHash(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            inputStream.close();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            bookImage.setImageURI(imageUri);

            // Resize the image view
            bookImage.getLayoutParams().height = 600;
            bookImage.getLayoutParams().width = 600;
            bookImage.requestLayout();

            // Hide the "Add Image" text
            addImageText.setVisibility(View.GONE);

            // ✅ Keep click listener active so user can reselect another image
            bookImage.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(intent, PICK_IMAGE);
            });
        }
    }
}