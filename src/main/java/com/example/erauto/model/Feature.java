package com.example.erauto.model;

import java.util.Objects;

// car option, N:M car <-> feature
public class Feature {
    private int id;
    private String name;

    public Feature() {
    }

    public Feature(String name) {
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Feature)) return false;
        Feature other = (Feature) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Feature{" + "id=" + id +
                ", name='" + name + '\'' + "}";
    }
}
