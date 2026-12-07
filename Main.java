package org.campuslibrary;

import org.campuslibrary.persistence.TextLibraryStore;
import org.campuslibrary.service.LibraryService;
import org.campuslibrary.ui.ConsoleApp;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Usage: java -jar campus-library-1.0.0.jar [data-file]");
            System.exit(2);
        }
        Path file = Path.of(args.length == 0 ? "data/library.tsv" : args[0]);
        TextLibraryStore store = new TextLibraryStore(file);
        try {
            LibraryService library = store.load(Clock.systemDefaultZone());
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleApp(library, store, scanner, System.out).run();
            }
        } catch (IOException ex) {
            System.err.println("Could not load library: " + ex.getMessage());
            System.err.println("Existing data was not modified. Correct the file or choose another path.");
            System.exit(1);
        }
    }
}
