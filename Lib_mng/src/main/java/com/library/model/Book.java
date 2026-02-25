package com.library.model;

/**
 * Represents a book in the library system
 */
public class Book {
    private int id;
    private String title;
    private String author;
    private Category category;
    private int totalCopies;
    private int availableCopies;
    private String isbn;
    private String shelfLocation;

    public Book() {
    }

    public Book(int id, String title, String author, Category category,
            int totalCopies, int availableCopies, String isbn, String shelfLocation) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.isbn = isbn;
        this.shelfLocation = shelfLocation;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getShelfLocation() {
        return shelfLocation;
    }

    public void setShelfLocation(String shelfLocation) {
        this.shelfLocation = shelfLocation;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", category=" + (category != null ? category.getName() : "None") +
                ", totalCopies=" + totalCopies +
                ", availableCopies=" + availableCopies +
                ", isbn='" + isbn + '\'' +
                ", shelfLocation='" + shelfLocation + '\'' +
                '}';
    }
}