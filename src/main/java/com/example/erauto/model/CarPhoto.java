package com.example.erauto.model;

import java.util.Objects;

// one photo of a car, N photos -> 1 car
public class CarPhoto {
    private int id;
    private int carId;
    private String url;
    private String caption;
    private int sortOrder;

    public CarPhoto() {
    }

    public CarPhoto(int carId, String url, String caption, int sortOrder) {
        this.carId = carId;
        this.url = url;
        this.caption = caption;
        this.sortOrder = sortOrder;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCarId() { return carId; }
    public void setCarId(int carId) { this.carId = carId; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CarPhoto)) return false;
        CarPhoto other = (CarPhoto) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CarPhoto{" + "id=" + id +
                ", carId=" + carId +
                ", caption='" + caption + '\'' + "}";
    }
}
