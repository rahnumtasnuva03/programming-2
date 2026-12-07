package org.campuslibrary.persistence;

import org.campuslibrary.domain.*;
import org.campuslibrary.service.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** UTF-8 tab-separated file. Save via temporary file to protect previous data. */
public final class TextLibraryStore {
    private static final String HEADER = "CAMPUS_LIBRARY_V1";
    private final Path file;

    public TextLibraryStore(Path file) { this.file = Objects.requireNonNull(file).toAbsolutePath(); }

    public LibraryService load(Clock clock) throws IOException {
        LibraryService library = new LibraryService(clock);
        if (Files.notExists(file)) return library;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) throw new IOException("Unrecognized library file header.");
            String line;
            int number = 1;
            while ((line = reader.readLine()) != null) {
                number++;
                String[] f = line.split("\t", -1);
                try {
                    switch (f[0]) {
                        case "BOOK" -> { requireFields(f, 4); library.addItem(new Book(f[1], f[2], f[3])); }
                        case "MAGAZINE" -> { requireFields(f, 4); library.addItem(new Magazine(f[1], f[2], f[3])); }
                        case "MEMBER" -> { requireFields(f, 3); library.registerMember(new Member(f[1], f[2])); }
                        case "LOAN" -> { requireFields(f, 4); library.restoreLoan(f[1], f[2], LocalDate.parse(f[3])); }
                        default -> throw new IllegalArgumentException("Unknown record type: " + f[0]);
                    }
                } catch (LibraryException | IllegalArgumentException | DateTimeException ex) {
                    throw new IOException("Invalid library data at line " + number + ": " + ex.getMessage(), ex);
                }
            }
        }
        return library;
    }

    private static void requireFields(String[] fields, int count) {
        if (fields.length != count) throw new IllegalArgumentException("Incorrect number of fields.");
    }

    public void save(LibraryService library) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "library-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                write(writer, HEADER);
                for (LibraryItem item : library.catalogue(new TitleOrder())) {
                    write(writer, item.type(), item.getId(), item.getTitle(), item.detail());
                }
                for (Member member : library.members()) write(writer, "MEMBER", member.getId(), member.getName());
                for (Loan loan : library.activeLoans()) {
                    write(writer, "LOAN", loan.getItem().getId(), loan.getMember().getId(), loan.getBorrowedOn().toString());
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void write(BufferedWriter writer, String... fields) throws IOException {
        writer.write(String.join("\t", fields));
        writer.newLine();
    }
}
