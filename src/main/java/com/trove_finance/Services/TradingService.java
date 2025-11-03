package com.trove_finance.Services;

import com.trove_finance.Models.AssetModel;
import com.trove_finance.Models.PortfolioModel;
import com.trove_finance.Models.UserModel;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TradingService {

    private final UserService userService;
    private final LeaderBoardService leaderboardService;


//    public TradingService(UserService userService, LeaderBoardService leaderboardService) {
//        this.userService = userService;
//        this.leaderboardService = leaderboardService;
//    }

    public TradingService(UserService userService, LeaderBoardService leaderboardService) {
        this.userService = userService;
        this.leaderboardService = leaderboardService;
    }
//
//    public synchronized void buy(UUID userId, String assetId, String name, double quantity, double price) {
//        if (quantity <= 0 || price < 0) throw new IllegalArgumentException("invalid quantity or price");
//        if (userService == null) throw new IllegalStateException("UserService is null");
//
//        System.out.println("Buying " + assetId + " " + name + " " + quantity + " " + price + " for userId=" + userId);
//
//        // fetch the user once from the shared userService
//        UserModel user = userService.getUser(userId);
//        if (user == null) {
//            throw new IllegalArgumentException("user not found: " + userId);
//        }
//
//        PortfolioModel p = user.getPortfolio();
//        if (p == null) {
//            throw new IllegalStateException("portfolio is null for user: " + userId);
//        }
//
//        double cost = quantity * price;
//        synchronized (p) {
//            if (p.getCashBalance() < cost) throw new IllegalArgumentException("insufficient funds");
//            p.withdrawCash(cost);
//            p.addOrUpdateAsset(new AssetModel(assetId, name, quantity, price));
//        }
//
//        // pass the user object — do NOT re-query a possibly different UserService instance
//        postTradeUpdate(user);
//    }

    public void buy(UUID userId, String assetId, String name, double quantity, double price) {
        long start = System.currentTimeMillis();
        System.out.println("[BUY] start userId=" + userId + " asset=" + assetId + " qty=" + quantity + " price=" + price);
        try {
            if (quantity <= 0 || price < 0) {
                throw new IllegalArgumentException("invalid quantity or price");
            }
            if (userService == null) {
                throw new IllegalStateException("UserService is null");
            }

            // 1) fetch user
            System.out.println("[BUY] looking up user " + userId);
            UserModel user = userService.getUser(userId);
            System.out.println("[BUY] lookup returned user=" + (user == null ? "null" : user.getUsername()));

            if (user == null) {
                throw new IllegalArgumentException("user not found: " + userId);
            }

            // 2) get portfolio
            PortfolioModel p = user.getPortfolio();
            System.out.println("[BUY] portfolio is " + (p == null ? "null" : "present"));

            if (p == null) {
                throw new IllegalStateException("portfolio is null for user: " + userId);
            }

            double cost = quantity * price;
            System.out.println("[BUY] cost=" + cost + ", cashBefore=" + p.getCashBalance());

            // 3) synchronized on portfolio only (narrow lock)
            synchronized (p) {
                System.out.println("[BUY] acquired lock on portfolio for user " + userId);
                if (p.getCashBalance() < cost) {
                    System.out.println("[BUY] insufficient funds: cash=" + p.getCashBalance() + " cost=" + cost);
                    throw new IllegalArgumentException("insufficient funds");
                }
                p.withdrawCash(cost);
                System.out.println("[BUY] withdrew cash, newCash=" + p.getCashBalance());
                p.addOrUpdateAsset(new AssetModel(assetId, name, quantity, price));
                System.out.println("[BUY] updated asset: " + assetId);
            }

            // 4) update gems and leaderboard — pass user object to avoid re-looking up
            System.out.println("[BUY] calling postTradeUpdate for user " + userId);
            postTradeUpdate(user);   // see safer version below
            System.out.println("[BUY] finished postTradeUpdate for user " + userId);

        } catch (Throwable t) {
            System.err.println("[BUY] ERROR for userId=" + userId + " : " + t.getClass().getName() + " - " + t.getMessage());
            t.printStackTrace(System.err);
            throw t instanceof RuntimeException ? (RuntimeException) t : new RuntimeException(t);
        } finally {
            System.out.println("[BUY] end (elapsed ms)=" + (System.currentTimeMillis() - start));
        }
    }

    public synchronized void sell(UUID userId, String assetId, double quantity, double price) {
        if (quantity <= 0 || price < 0) throw new IllegalArgumentException("invalid quantity or price");
        UserModel user = userService.getUser(userId);
        if (user == null) throw new IllegalArgumentException("user not found: " + userId);

        PortfolioModel p = user.getPortfolio();
        synchronized (p) {
            AssetModel a = p.getAsset(assetId);
            if (a == null || a.getQuantity() < quantity) throw new IllegalArgumentException("insufficient asset quantity");
            a.setQuantity(a.getQuantity() - quantity);
            a.setPrice(price);
            p.depositCash(quantity * price);
            if (a.getQuantity() == 0) p.removeAsset(assetId);
        }

        postTradeUpdate(user);
    }


    private void postTradeUpdate(UserModel user) {
        if (user == null) throw new IllegalArgumentException("user is null");
        if (leaderboardService == null) throw new IllegalStateException("leaderboardService is null");

        synchronized (user) {
            user.incrementTradeCount();
            user.addGems(1);

            int tc = user.getTradeCount();
            if (tc == 5) user.addGems(5);
            else if (tc == 10) user.addGems(10);
        }

        // update ranks using the same userService instance
        leaderboardService.updateRanks(userService.allUsers());
    }


//    public Map<String, Object> getUserStats(UUID userId) {
//        UserService u = userService;
//        if (u == null) return null;
//        return Map.of(
//                "userId", u.getUser(userId),
//                "username", u.getUser(userId).getUsername(),
//                "gems", u.getUser(userId).getGemCount(),
//                "rank", u.getUser(userId).getRank(),
//                "tradeCount", u.getUser(userId).getTradeCount(),
//                "portfolioValue", u.getUser(userId).getPortfolio().portfolioValue(),
//                "cashBalance", u.getUser(userId).getPortfolio().getCashBalance(),
//                "assets", u.getUser(userId).getPortfolio().getAsset(getUserStats(userId).get(userId).toString())
//        );
//    }

    public Map<String, Object> getUserStats(UUID userId) {
        System.out.println("I got to user stats, in trading service");
        if (userService == null) return null;

        // Lookup user once and check for null
        UserModel user = userService.getUser(userId);
        System.out.println(user);
        if (user == null) {
            return null; // caller (controller) should return 404 based on this
        }

        System.out.println(user);

        PortfolioModel p = user.getPortfolio();

        // Safely build assets list (avoid calling methods that may not exist)
        Object assetsObj = null;
        if (p != null) {
            // Prefer a method that returns all assets, e.g. listAssets() or getAssets()
            // If PortfolioModel doesn't have such method, see the helper below to add it.
            try {
                assetsObj = p.listAssets(); // change to p.getAssets() if your method is named that
            } catch (NoSuchMethodError e) {
                // fallback: if portfolio doesn't expose the list, return null or an empty list
                assetsObj = List.of();
            }
        } else {
            assetsObj = List.of();
        }

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("userId", user.getUserId().toString());
        stats.put("username", user.getUsername());
        stats.put("gems", user.getGemCount());
        stats.put("rank", user.getRank());
        stats.put("tradeCount", user.getTradeCount());
        stats.put("portfolioValue", p != null ? p.portfolioValue() : 0.0);
        stats.put("cashBalance", p != null ? p.getCashBalance() : 0.0);
        stats.put("assets", assetsObj);

        return stats;
    }
    public List<UserModel> topNLeaderboard(int n) { return leaderboardService.topN(userService.allUsers(), n); }
}


