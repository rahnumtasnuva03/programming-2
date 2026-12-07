package org.campuslibrary.domain;

public abstract class LibraryItem {
    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {
        this.id = Validation.id(id);
        this.title = Validation.text(title, "Title");
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public abstract int loanDays();
    public abstract String type();
    public abstract String detail();
}
