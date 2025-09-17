package com.khoana.prmslot4.domain.entity;

import java.util.Objects;

public class Note {
    private final String id;
    private final String content;

    public Note(String id, String content) {
        this.id = id;
        this.content = content;
    }

    public String getId() { return id; }
    public String getContent() { return content; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}


