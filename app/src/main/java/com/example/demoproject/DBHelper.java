package com.example.demoproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "BooksDB";
    private static final int DB_VERSION = 2; // ⬅️ bumped for new imageHash column

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "author TEXT," +
                "description TEXT," +
                "genre TEXT," +
                "imagePath TEXT," +
                "imageHash TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS books");
        onCreate(db);
    }

    // ✅ Check if exact same book already exists
    public boolean exactBookExists(String title, String author, String description, String genre, String imageHash) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                "books",
                new String[]{"id"},
                "title = ? AND author = ? AND description = ? AND genre = ? AND imageHash = ?",
                new String[]{title, author, description, genre, imageHash},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ✅ Check if a book with the same title already exists
    public boolean titleExists(String title) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                "books",
                new String[]{"id"},
                "title = ?",
                new String[]{title},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ✅ Check if a book with the same image already exists
    public boolean imageExists(String imageHash) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                "books",
                new String[]{"id"},
                "imageHash = ?",
                new String[]{imageHash},
                null, null, null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ✅ Insert a new book
    public void insertBook(String title, String author, String description, String genre, String imagePath, String imageHash) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("author", author);
        values.put("description", description);
        values.put("genre", genre);
        values.put("imagePath", imagePath);
        values.put("imageHash", imageHash);
        db.insert("books", null, values);
        db.close();
    }

    // Get books by genre
    public List<Book> getBooksByGenre(String genre) {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("books", null, "genre=?", new String[]{genre}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                books.add(new Book(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("author")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("imagePath"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return books;
    }

    // Get all books
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM books", null);

        if (cursor.moveToFirst()) {
            do {
                books.add(new Book(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("author")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("imagePath"))
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return books;
    }

    // Delete book by title + author
    public boolean deleteBook(String title, String author) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("books", "title=? AND author=?", new String[]{title, author});
        db.close();
        return rows > 0;
    }

    // Search books by title keyword
    public List<Book> searchBooksByName(String keyword) {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM books WHERE title LIKE ?",
                new String[]{"%" + keyword + "%"});
        if (cursor.moveToFirst()) {
            do {
                books.add(new Book(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("author")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                        cursor.getString(cursor.getColumnIndexOrThrow("imagePath"))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return books;
    }

    // Get all book titles
    public List<String> getAllBookNames() {
        List<String> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT title FROM books", null);
        if (cursor.moveToFirst()) {
            do {
                books.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return books;
    }

    // Get author by book name
    public String getAuthorByBookName(String bookName) {
        String author = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT author FROM books WHERE title = ?", new String[]{bookName});
        if (cursor.moveToFirst()) {
            author = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return author;
    }
}
