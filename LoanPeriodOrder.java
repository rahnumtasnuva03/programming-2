package org.campuslibrary.service;

import java.util.Comparator;
import org.campuslibrary.domain.LibraryItem;

public final class LoanPeriodOrder implements CatalogueOrder {
    @Override public Comparator<LibraryItem> comparator() {
        return Comparator.comparingInt(LibraryItem::loanDays).thenComparing(LibraryItem::getId);
    }
}
