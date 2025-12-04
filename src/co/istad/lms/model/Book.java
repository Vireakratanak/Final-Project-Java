// src/main/java/co/istad/lms/model/Book.java
package co.istad.lms.model;

import java.util.Objects;

public class Book {
    private final String id;
    private String title;
    private String author;
    private int totalCopies;
    private int availableCopies;

    public Book(String id, String title, String author, int totalCopies) {
        if (id == null || id.trim().isEmpty() ||
                title == null || title.trim().isEmpty() ||
                author == null || author.trim().isEmpty() ||
                totalCopies < 0) {
            throw new IllegalArgumentException("Book details cannot be null/empty, and total copies cannot be negative.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // --- Getters ---
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    // --- Setters (for editable fields) ---
    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }
    public void setAuthor(String author) {
        if (author != null && !author.trim().isEmpty()) {
            this.author = author.trim();
        }
    }
    public void setTotalCopies(int totalCopies) {
        if (totalCopies >= 0) {
            int oldTotal = this.totalCopies;
            this.totalCopies = totalCopies;
            // Adjust available copies based on new total, but not below 0
            this.availableCopies += (totalCopies - oldTotal);
            if (this.availableCopies < 0) {
                this.availableCopies = 0; // Prevent negative available copies if total reduced below borrowed
            }
        }
    }
    // No setter for ISBN as it's a unique identifier

    // --- Methods for managing availability ---
    public boolean borrowCopy() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    public void returnCopy() {
        if (availableCopies < totalCopies) { // Ensure available doesn't exceed total
            availableCopies++;
        }
    }

    // --- Utility Methods ---
    @Override
    public String toString() {
        return "ID: " + id + ", Title: '" + title + "', Author: '" + author +
                "', Total: " + totalCopies + ", Available: " + availableCopies;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}