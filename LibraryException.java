package org.campuslibrary.domain;

/** A violation of a library rule or invalid domain input. */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) { super(message); }
}
