package org.campuslibrary.domain;

public final class Book extends LibraryItem {
    private final String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = Validation.text(author, "Author");
    }

    @Override public int loanDays() { return 14; }
    @Override public String type() { return "BOOK"; }
    @Override public String detail() { return author; }
}
