package com.trove_finance.Models;

import com.trove_finance.Services.UserService;
import lombok.Getter;

import java.util.UUID;

public class UserModel extends UserService {
    @Getter
    private final UUID userId;
    @Getter
    private final String username;
    private int gemCount = 0;
    private int rank = -1;
    private int tradeCount = 0;
    @Getter
    private final PortfolioModel portfolio;


    public UserModel(String username, double initialCash) {
        this.userId = UUID.randomUUID();
        this.username = username;
        this.portfolio = new PortfolioModel(initialCash);
    }


    public synchronized int getGemCount() { return gemCount; }
    public synchronized void addGems(int g) { gemCount += g; }
    public synchronized int getRank() { return rank; }
    public synchronized void setRank(int r) { rank = r; }
    public synchronized int getTradeCount() { return tradeCount; }
    public synchronized void incrementTradeCount() { tradeCount++; }

}
