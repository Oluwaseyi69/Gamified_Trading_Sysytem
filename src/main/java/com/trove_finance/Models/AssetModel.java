package com.trove_finance.Models;

import lombok.Setter;

public class AssetModel {
    private final String assetId;
    private final String name;
    @Setter
    private double quantity;
    @Setter
    private double price;


    public AssetModel(String assetId, String name, double quantity, double price) {
        this.assetId = assetId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public AssetModel(String assetId, String name) {
        this.assetId = assetId;
        this.name = name;
    }


    public String getAssetId() { return assetId; }
    public String getName() { return name; }
    public double getQuantity() { return quantity; }

    public double getPrice() { return price; }

    public double value() { return quantity * price; }
}
