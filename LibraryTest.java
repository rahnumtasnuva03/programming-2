package org.campuslibrary;

import org.campuslibrary.domain.*;
import org.campuslibrary.persistence.TextLibraryStore;
import org.campuslibrary.service.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-29T12:00:00Z"), ZoneOffset.UTC);
    @TempDir Path temp;
    private LibraryService library;

    @BeforeEach void setup() {
        library = new LibraryService(CLOCK);
        library.addItem(new Book("B1", "Algorithms", "A. Author"));
        library.addItem(new Magazine("M1", "Science Weekly", "November"));
        library.registerMember(new Member("S1", "Sam"));
    }

    @Test void dueDatesUseRuntimeItemType() {
        assertEquals(LocalDate.of(2026, 12, 13), library.borrow("B1", "S1").getDueOn());
        assertEquals(LocalDate.of(2026, 12, 6), library.borrow("M1", "S1").getDueOn());
    }
    @Test void duplicateItemAndMemberRejected() {
        assertThrows(LibraryException.class, () -> library.addItem(new Magazine("b1", "Other", "1")));
        assertThrows(LibraryException.class, () -> library.registerMember(new Member("s1", "Other")));
    }
    @Test void invalidInputRejected() {
        assertThrows(LibraryException.class, () -> new Book("bad id", "Title", "Author"));
        assertThrows(LibraryException.class, () -> new Member("S2", " "));
        assertThrows(LibraryException.class, () -> new Magazine("M2", "Bad\tTitle", "1"));
    }
    @Test void cannotBorrowMissingOrAlreadyLoanedItem() {
        assertThrows(LibraryException.class, () -> library.borrow("B9", "S1"));
        assertThrows(LibraryException.class, () -> library.borrow("B1", "S9"));
        library.borrow("B1", "S1");
        assertThrows(LibraryException.class, () -> library.borrow("B1", "S1"));
        assertFalse(library.isAvailable("B1"));
    }
    @Test void returnMakesItemAvailableAgain() {
        assertThrows(LibraryException.class, () -> library.returnItem("B1"));
        library.borrow("B1", "S1");
        library.returnItem("B1");
        assertTrue(library.isAvailable("B1"));
        assertTrue(library.activeLoans().isEmpty());
        assertDoesNotThrow(() -> library.borrow("B1", "S1"));
    }
    @Test void strategyChangesSortOrder() {
        assertEquals(List.of("B1", "M1"), ids(library.catalogue(new TitleOrder())));
        assertEquals(List.of("M1", "B1"), ids(library.catalogue(new LoanPeriodOrder())));
    }
    @Test void overdueStartsDayAfterDueDate() {
        Loan loan = library.borrow("M1", "S1");
        assertFalse(loan.isOverdue(loan.getDueOn()));
        assertTrue(loan.isOverdue(loan.getDueOn().plusDays(1)));
    }
    @Test void persistenceRestoresTypesMembersAndLoans() throws IOException {
        TextLibraryStore store = new TextLibraryStore(temp.resolve("data/library.tsv"));
        library.borrow("B1", "S1");
        store.save(library);
        LibraryService restored = store.load(CLOCK);
        assertEquals(2, restored.catalogue(new TitleOrder()).size());
        assertInstanceOf(Book.class, restored.catalogue(new TitleOrder()).get(0));
        assertInstanceOf(Magazine.class, restored.catalogue(new TitleOrder()).get(1));
        assertEquals("Sam", restored.members().get(0).getName());
        assertEquals(LocalDate.of(2026, 12, 13), restored.activeLoans().get(0).getDueOn());
        assertFalse(restored.isAvailable("B1"));
        restored.returnItem("B1");
        store.save(restored);
        assertTrue(store.load(CLOCK).isAvailable("B1"));
    }
    @Test void missingFileStartsEmpty() throws IOException {
        assertTrue(new TextLibraryStore(temp.resolve("missing.tsv")).load(CLOCK).members().isEmpty());
    }
    @Test void corruptedFileRejectedWithoutModification() throws IOException {
        Path file = temp.resolve("invalid.tsv");
        String contents = "CAMPUS_LIBRARY_V1\nLOAN\tB1\tS1\t2026-11-29\n";
        Files.writeString(file, contents);
        assertThrows(IOException.class, () -> new TextLibraryStore(file).load(CLOCK));
        assertEquals(contents, Files.readString(file));
    }
    private List<String> ids(List<LibraryItem> items) {
        return items.stream().map(LibraryItem::getId).toList();
    }
}
