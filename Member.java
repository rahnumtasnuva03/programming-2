package org.campuslibrary.domain;

public final class Member {
    private final String id;
    private final String name;

    public Member(String id, String name) {
        this.id = Validation.id(id);
        this.name = Validation.text(name, "Name");
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
