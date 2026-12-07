package org.campuslibrary.service;

import java.util.Comparator;
import org.campuslibrary.domain.LibraryItem;

/** Strategy contract for ordering a catalogue. */
public interface CatalogueOrder {
    Comparator<LibraryItem> comparator();
}
