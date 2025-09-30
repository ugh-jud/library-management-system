package com.example.demoproject;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.Gravity;
import android.widget.PopupWindow;
import android.graphics.drawable.ColorDrawable;

import java.util.List;

public class BookAdapter extends BaseAdapter {

    Context context;
    List<Book> books;

    public BookAdapter(Context context, List<Book> books) {
        this.context = context;
        this.books = books;
    }

    @Override
    public int getCount() {
        return books.size();
    }

    @Override
    public Object getItem(int position) {
        return books.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        }

        ImageView imageView = convertView.findViewById(R.id.bookCover);
        Book book = books.get(position);

        // ✅ Show book cover in grid/list item
        imageView.setImageBitmap(BitmapFactory.decodeFile(book.getImagePath()));

        // ✅ Click opens popup (only text)
        imageView.setOnClickListener(v -> showBookPopup(book));

        return convertView;
    }

    private void showBookPopup(Book book) {
        // Inflate popup layout
        View popupView = LayoutInflater.from(context).inflate(R.layout.popup_book_details, null);

        // Bind views
        TextView popupTitle = popupView.findViewById(R.id.book_title);
        TextView popupAuthor = popupView.findViewById(R.id.book_author);
        TextView popupDesc = popupView.findViewById(R.id.book_desc);

        // Set text
        popupTitle.setText(book.getTitle());
        popupAuthor.setText("Author: " + book.getAuthor());
        popupDesc.setText("Description: " + book.getDescription());

        // Create PopupWindow
        PopupWindow popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true // focusable -> allows dismiss on outside touch
        );

        // Needed so outside touch works
        popupWindow.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popupWindow.setOutsideTouchable(true);

        // Show popup in center of screen
        popupWindow.showAtLocation(popupView, Gravity.CENTER, 0, 0);
    }

}
