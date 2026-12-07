package org.campuslibrary.ui;

import org.campuslibrary.domain.*;
import org.campuslibrary.service.*;
import org.campuslibrary.persistence.TextLibraryStore;
import java.io.IOException;
import java.io.PrintStream;
import java.util.*;

public final class ConsoleApp {
    private final LibraryService library;
    private final TextLibraryStore store;
    private final Scanner input;
    private final PrintStream out;
    private boolean dirty;

    public ConsoleApp(LibraryService library, TextLibraryStore store, Scanner input, PrintStream out) {
        this.library = library;
        this.store = store;
        this.input = input;
        this.out = out;
    }

    public void run() {
        out.println("Campus Library - Lending Desk");
        while (true) {
            menu();
            try {
                String choice = ask("Choice: ");
                switch (choice) {
                    case "1" -> { library.addItem(new Book(ask("Item ID: "), ask("Title: "), ask("Author: "))); changed("Book added."); }
                    case "2" -> { library.addItem(new Magazine(ask("Item ID: "), ask("Title: "), ask("Issue: "))); changed("Magazine added."); }
                    case "3" -> { library.registerMember(new Member(ask("Member ID: "), ask("Name: "))); changed("Member registered."); }
                    case "4" -> {
                        String order = ask("Sort by 1. Title or 2. Loan period: ");
                        switch (order) {
                            case "1" -> showCatalogue(new TitleOrder());
                            case "2" -> showCatalogue(new LoanPeriodOrder());
                            default -> out.println("Invalid sorting option.");
                        }
                    }
                    case "5" -> {
                        Loan loan = library.borrow(ask("Item ID: "), ask("Member ID: "));
                        changed("Loan recorded. Due: " + loan.getDueOn());
                    }
                    case "6" -> { library.returnItem(ask("Item ID: ")); changed("Item returned."); }
                    case "7" -> showLoans();
                    case "8" -> showMembers();
                    case "9" -> save();
                    case "0" -> {
                        if (!dirty || save()) { out.println("Goodbye."); return; }
                        out.println("Unsaved changes remain. Retry save or choose 0 again after fixing storage.");
                    }
                    default -> out.println("Invalid menu choice.");
                }
            } catch (LibraryException ex) {
                out.println("Error: " + ex.getMessage());
            } catch (NoSuchElementException ex) {
                if (dirty && !save()) out.println("Warning: unsaved changes were lost when input ended.");
                out.println("Input ended. Goodbye.");
                return;
            }
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        return input.nextLine().strip();
    }

    private void changed(String message) {
        dirty = true;
        out.println(message);
        save();
    }

    private boolean save() {
        try {
            store.save(library);
            dirty = false;
            out.println("Data saved.");
            return true;
        } catch (IOException ex) {
            out.println("Save failed: " + ex.getMessage() + ". Changes are still in memory; choose 9 to retry.");
            return false;
        }
    }

    private void menu() {
        out.println("\n1. Add book\n2. Add magazine\n3. Register member\n4. List catalogue\n5. Borrow item\n6. Return item\n7. List active loans\n8. List members\n9. Save data\n0. Exit");
    }

    private void showCatalogue(CatalogueOrder order) {
        List<LibraryItem> items = library.catalogue(order);
        if (items.isEmpty()) out.println("Catalogue is empty.");
        for (LibraryItem item : items) {
            out.printf("%s | %s | %s | %s | %d days | %s%n", item.getId(), item.type(), item.getTitle(),
                    item.detail(), item.loanDays(), library.isAvailable(item.getId()) ? "AVAILABLE" : "ON LOAN");
        }
    }

    private void showMembers() {
        if (library.members().isEmpty()) out.println("No members registered.");
        for (Member member : library.members()) out.printf("%s | %s%n", member.getId(), member.getName());
    }

    private void showLoans() {
        if (library.activeLoans().isEmpty()) out.println("No active loans.");
        for (Loan loan : library.activeLoans()) {
            out.printf("%s (%s) -> %s (%s) | Borrowed: %s | Due: %s | %s%n", loan.getItem().getId(),
                    loan.getItem().getTitle(), loan.getMember().getId(), loan.getMember().getName(),
                    loan.getBorrowedOn(), loan.getDueOn(), loan.isOverdue(library.today()) ? "OVERDUE" : "ACTIVE");
        }
    }
}
