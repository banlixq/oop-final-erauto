package com.example.erauto.model;

import java.util.Objects;

// car brand, 1:N brand -> cars
public class Brand {
    private int id;
    private String name;
    private String country;

    public Brand() {
    }

    public Brand(String name, String country) {
        this.name = name;
        this.country = country;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Brand)) return false;
        Brand other = (Brand) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Brand{" + "id=" + id +
                ", name='" + name + '\'' +
                ", country='" + country + '\'' + "}";
    }
}
