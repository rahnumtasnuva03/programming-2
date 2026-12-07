package org.campuslibrary.domain;

public final class Magazine extends LibraryItem {
    private final String issue;

    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = Validation.text(issue, "Issue");
    }

    @Override public int loanDays() { return 7; }
    @Override public String type() { return "MAGAZINE"; }
    @Override public String detail() { return issue; }
}
