package com.joysistvi.printingapp.model;

public class Service {
    private int id;
    private String name;
    private Double basePrice;
    private Double baseCost;
    private boolean archived;

    public Service() {
    }

    public Service(int id,
            String name,
            Double basePrice,
            Double baseCost,
            boolean archived) {
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.baseCost = baseCost;
        this.archived = archived;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(Double basePrice) {
        this.basePrice = basePrice;
    }

    public Double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(Double baseCost) {
        this.baseCost = baseCost;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
