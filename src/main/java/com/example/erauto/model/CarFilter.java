package com.example.erauto.model;

// filter from the catalog: /api/cars?brandId=1&priceFrom=10000&fuel=Гибрид
// null means "not chosen", so the field is not used in WHERE
public class CarFilter {
    private Integer brandId;
    private Integer showroomId;
    private Integer priceFrom;
    private Integer priceTo;
    private Integer yearFrom;
    private Integer yearTo;
    private Double engineFrom;
    private Double engineTo;
    private String fuel;
    private String body;
    private String gearbox;
    private String condition; // new or used
    private String model;     // search by model name
    private String sort;      // price_asc, price_desc, year_desc

    public Integer getBrandId() { return brandId; }
    public void setBrandId(Integer brandId) { this.brandId = brandId; }

    public Integer getShowroomId() { return showroomId; }
    public void setShowroomId(Integer showroomId) { this.showroomId = showroomId; }

    public Integer getPriceFrom() { return priceFrom; }
    public void setPriceFrom(Integer priceFrom) { this.priceFrom = priceFrom; }

    public Integer getPriceTo() { return priceTo; }
    public void setPriceTo(Integer priceTo) { this.priceTo = priceTo; }

    public Integer getYearFrom() { return yearFrom; }
    public void setYearFrom(Integer yearFrom) { this.yearFrom = yearFrom; }

    public Integer getYearTo() { return yearTo; }
    public void setYearTo(Integer yearTo) { this.yearTo = yearTo; }

    public Double getEngineFrom() { return engineFrom; }
    public void setEngineFrom(Double engineFrom) { this.engineFrom = engineFrom; }

    public Double getEngineTo() { return engineTo; }
    public void setEngineTo(Double engineTo) { this.engineTo = engineTo; }

    public String getFuel() { return fuel; }
    public void setFuel(String fuel) { this.fuel = fuel; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getGearbox() { return gearbox; }
    public void setGearbox(String gearbox) { this.gearbox = gearbox; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
