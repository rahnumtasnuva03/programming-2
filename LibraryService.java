package org.campuslibrary.service;

import org.campuslibrary.domain.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

public final class LibraryService {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Loan> activeLoans = new LinkedHashMap<>();
    private final Clock clock;

    public LibraryService(Clock clock) { this.clock = Objects.requireNonNull(clock); }
    public LocalDate today() { return LocalDate.now(clock); }

    public void addItem(LibraryItem item) {
        Objects.requireNonNull(item);
        if (items.putIfAbsent(item.getId(), item) != null) {
            throw new LibraryException("Item ID already exists: " + item.getId());
        }
    }

    public void registerMember(Member member) {
        Objects.requireNonNull(member);
        if (members.putIfAbsent(member.getId(), member) != null) {
            throw new LibraryException("Member ID already exists: " + member.getId());
        }
    }

    public Loan borrow(String itemId, String memberId) {
        return restoreLoan(itemId, memberId, today());
    }

    /** Rebuild an active loan from saved data using the same domain rules. */
    public Loan restoreLoan(String itemId, String memberId, LocalDate borrowedOn) {
        LibraryItem item = requireItem(itemId);
        Member member = members.get(Validation.id(memberId));
        if (member == null) throw new LibraryException("Member not found: " + memberId);
        if (activeLoans.containsKey(item.getId())) throw new LibraryException("Item is already on loan: " + item.getId());
        if (borrowedOn == null || borrowedOn.isAfter(today())) throw new LibraryException("Invalid borrowing date.");
        Loan loan = new Loan(item, member, borrowedOn);
        activeLoans.put(item.getId(), loan);
        return loan;
    }

    public void returnItem(String itemId) {
        LibraryItem item = requireItem(itemId);
        if (activeLoans.remove(item.getId()) == null) throw new LibraryException("Item is not on loan: " + item.getId());
    }

    private LibraryItem requireItem(String id) {
        LibraryItem item = items.get(Validation.id(id));
        if (item == null) throw new LibraryException("Item not found: " + id);
        return item;
    }

    public boolean isAvailable(String itemId) {
        return !activeLoans.containsKey(requireItem(itemId).getId());
    }

    public List<LibraryItem> catalogue(CatalogueOrder order) {
        List<LibraryItem> result = new ArrayList<>(items.values());
        result.sort(Objects.requireNonNull(order).comparator());
        return List.copyOf(result);
    }

    public List<Member> members() { return List.copyOf(members.values()); }
    public List<Loan> activeLoans() { return List.copyOf(activeLoans.values()); }
}
