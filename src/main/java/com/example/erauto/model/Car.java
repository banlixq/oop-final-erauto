package com.example.erauto.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// car for sale
public class Car {
    private int id;
    private int brandId;
    private Integer showroomId; // null for a private listing
    private Integer sellerId; // customer who sells the car, null for dealer cars
    private String model;
    private int releaseYear;
    private int price;
    private int mileage;
    private String fuel;
    private double engineVolume;
    private String gearbox;
    private String drive;
    private String body;
    private String color;
    private String status;
    private String description;
    private String phone;

    private String brandName; // from JOIN brand
    private String showroomName;
    private String sellerName; // from JOIN customer
    private String sellerPhone; // from JOIN showroom
    private String mainPhoto; // first photo for the card
    private List<CarPhoto> photos = new ArrayList<>(); // 1:N photos
    private List<Feature> features = new ArrayList<>(); // N:M options
    private List<Integer> featureIds = new ArrayList<>(); // option ids from the admin form

    public Car() {
    }

    public Car(int brandId, int showroomId, String model, int releaseYear, int price, int mileage, String fuel, double engineVolume, String gearbox, String drive, String body, String color, String status, String description) {
        this.brandId = brandId;
        this.showroomId = showroomId;
        this.model = model;
        this.releaseYear = releaseYear;
        this.price = price;
        this.mileage = mileage;
        this.fuel = fuel;
        this.engineVolume = engineVolume;
        this.gearbox = gearbox;
        this.drive = drive;
        this.body = body;
        this.color = color;
        this.status = status;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBrandId() { return brandId; }
    public void setBrandId(int brandId) { this.brandId = brandId; }

    public Integer getShowroomId() { return showroomId; }
    public void setShowroomId(Integer showroomId) { this.showroomId = showroomId; }

    public Integer getSellerId() { return sellerId; }
    public void setSellerId(Integer sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }

    public String getFuel() { return fuel; }
    public void setFuel(String fuel) { this.fuel = fuel; }

    public double getEngineVolume() { return engineVolume; }
    public void setEngineVolume(double engineVolume) { this.engineVolume = engineVolume; }

    public String getGearbox() { return gearbox; }
    public void setGearbox(String gearbox) { this.gearbox = gearbox; }

    public String getDrive() { return drive; }
    public void setDrive(String drive) { this.drive = drive; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public String getShowroomName() { return showroomName; }
    public void setShowroomName(String showroomName) { this.showroomName = showroomName; }

    public String getMainPhoto() { return mainPhoto; }
    public void setMainPhoto(String mainPhoto) { this.mainPhoto = mainPhoto; }

    public List<CarPhoto> getPhotos() { return photos; }
    public void setPhotos(List<CarPhoto> photos) { this.photos = photos; }

    public List<Feature> getFeatures() { return features; }
    public void setFeatures(List<Feature> features) { this.features = features; }

    public List<Integer> getFeatureIds() { return featureIds; }
    public void setFeatureIds(List<Integer> featureIds) { this.featureIds = featureIds; }

    // two objects are equal if they have the same id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car)) return false;
        Car other = (Car) o;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Car{" + "id=" + id +
                ", brandName='" + brandName + '\'' +
                ", model='" + model + '\'' +
                ", releaseYear=" + releaseYear +
                ", price=" + price + "}";
    }
}
