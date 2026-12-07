package org.campuslibrary.service;

import java.util.Comparator;
import org.campuslibrary.domain.LibraryItem;

public final class TitleOrder implements CatalogueOrder {
    @Override public Comparator<LibraryItem> comparator() {
        return Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(LibraryItem::getId);
    }
}
