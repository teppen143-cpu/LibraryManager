package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private String borrowerName;

    public Book(int id, String title, String author, int year, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
        borrowerName = null;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre must be selected.");
        }
        this.genre = genre.trim();
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getStatus() {
        return isBorrowed() ? "Borrowed" : "Available";
    }

    @Override
    public void borrow(String name) {
        if (isBorrowed()) {
            throw new IllegalStateException("This book is already borrowed.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower's name cannot be empty.");
        }
        borrowerName = name.trim();
    }

    @Override
    public void returnItem() {
        if (!isBorrowed()) {
            throw new IllegalStateException("This book is already available.");
        }
        borrowerName = null;
    }

    @Override
    public boolean isBorrowed() {
        return borrowerName != null;
    }

    @Override
    public String getDetails() {
        String status = isBorrowed()
                ? "Borrowed by " + borrowerName
                : "Available";

        return "Book Details\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Author: " + author + "\n"
                + "Year: " + getYear() + "\n"
                + "Genre: " + genre + "\n"
                + "Status: " + status;
    }
}
