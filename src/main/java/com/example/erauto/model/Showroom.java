package com.example.erauto.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// car dealership, N:M showroom <-> brands
public class Showroom {
    private int id;
    private String name;
    private String address;
    private String phone;
    private String hours;
    private double lat;
    private double lng;
    private String description;

    private List<Brand> brands = new ArrayList<>(); // N:M brands from showroom_brand
    private int carCount; // how many cars, counted with COUNT(*)
    private List<Integer> brandIds = new ArrayList<>(); // brand ids from the admin form

    public Showroom() {
    }

    public Showroom(String name, String address, String phone, String hours, double lat, double lng, String description) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.hours = hours;
        this.lat = lat;
        this.lng = lng;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getHours() { return hours; }
    public void setHours(String hours) { this.hours = hours; }

    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }

    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Brand> getBrands() { return brands; }
    public void setBrands(List<Brand> brands) { this.brands = brands; }

    public int getCarCount() { return carCount; }
    public void setCarCount(int carCount) { this.carCount = carCount; }

    public List<Integer> getBrandIds() { return brandIds; }
    public void setBrandIds(List<Integer> brandIds) { this.brandIds = brandIds; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Showroom)) return false;
        Showroom other = (Showroom) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Showroom{" + "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' + "}";
    }
}
