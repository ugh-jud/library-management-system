# 📚 LIBRAX – Library Management App

## 📌 Overview

LIBRAX is an Android-based Library Management Application designed to simplify book organization and access. It allows users to efficiently manage a collection of books with features like adding, removing, categorizing, and searching.

The app focuses on **ease of use, structured data management, and a clean UI**, making it suitable for small libraries or personal book collections.

---

## ✨ Features

* ➕ **Add Books**

  * Add book title, author, description, genre, and cover image

* ➖ **Remove Books**

  * Delete books easily with auto-suggestions

* 🔍 **Search Functionality**

  * Real-time search using book names
  * Displays results dynamically

* 📂 **Category Filtering**

  * Browse books by genres like Comedy, Horror, Sci-Fi, etc.

* 🖼️ **Book Details Popup**

  * View title, author, and description on click

* 🗂️ **Dynamic Grid View**

  * Displays books in a structured visual layout

---

## 🧠 Problem Solved

Managing books manually can be inefficient and unorganized. LIBRAX provides a digital solution to:

* Store book details systematically
* Quickly search and access books
* Organize books by categories

---

## 🛠️ Tech Stack

* **Platform:** Android
* **Language:** Java
* **IDE:** Android Studio
* **Database:** SQLite (via DBHelper)
* **UI:** XML Layouts (GridView, SearchView, etc.)
* **Storage:** Internal storage for images

---

## ⚙️ Core Modules

* 📱 **Main Module** – Displays all books in grid format
* 🔍 **Search Module** – Handles real-time search
* ➕ **Add Book Module** – Inserts book into database
* ➖ **Remove Book Module** – Deletes selected book
* 📂 **Category Module** – Filters books by genre

---

## 📸 Screens

* Home screen with book grid
* Add book interface
* Search screen with results
* Category-based listing

---

## 🔒 Data Handling

* Uses SQLite database for storing book data
* Images saved in internal storage
* Efficient retrieval using helper methods

---

## 🔮 Future Enhancements

* Cloud sync (Firebase)
* User authentication
* Book issue/return system
* Barcode scanning
* Dark mode UI

---

