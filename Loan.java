package org.campuslibrary.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class Loan {
    private final LibraryItem item;
    private final Member member;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;

    public Loan(LibraryItem item, Member member, LocalDate borrowedOn) {
        this.item = Objects.requireNonNull(item);
        this.member = Objects.requireNonNull(member);
        this.borrowedOn = Objects.requireNonNull(borrowedOn);
        // Runtime dispatch: the actual item type determines the loan period.
        this.dueOn = borrowedOn.plusDays(item.loanDays());
    }

    public LibraryItem getItem() { return item; }
    public Member getMember() { return member; }
    public LocalDate getBorrowedOn() { return borrowedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public boolean isOverdue(LocalDate today) { return today.isAfter(dueOn); }
}
