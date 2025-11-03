package com.trove_finance.Models;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public class PortfolioModel {
    private final Map<String, AssetModel> assets = new ConcurrentHashMap<>();
    private double cashBalance;


    public PortfolioModel(double initialCash) { this.cashBalance = initialCash; }


    public synchronized void addOrUpdateAsset(AssetModel asset) {
        assets.merge(asset.getAssetId(), asset, (oldA, newA) -> {
            oldA.setQuantity(oldA.getQuantity() + newA.getQuantity());
            oldA.setPrice(newA.getPrice());
            return oldA;
        });
    }


    public synchronized void removeAsset(String assetId) { assets.remove(assetId); }
    public AssetModel getAsset(String assetId) { return assets.get(assetId); }
    public Collection<AssetModel> listAssets() { return Collections.unmodifiableCollection(assets.values()); }
    public synchronized double portfolioValue() {
        double total = cashBalance;
        for (AssetModel a : assets.values()) total += a.value();
        return total;
    }
    public synchronized double getCashBalance() { return cashBalance; }
    public synchronized void depositCash(double amount) { this.cashBalance += amount; }
    public synchronized void withdrawCash(double amount) { this.cashBalance -= amount; }
}
