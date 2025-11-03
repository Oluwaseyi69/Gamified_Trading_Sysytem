//package com.trove_finance.Controllers;
//
//import com.trove_finance.Dtos.TradeRequest;
//import com.trove_finance.Services.LeaderBoardService;
//import com.trove_finance.Services.TradingService;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//import java.util.UUID;
//@RestController
//@RequestMapping("/api/trades")
//public class TradingController {
//    private final UserController userController = new UserController();
//    private final TradingService tradingService = new TradingService(userController.getUserService(), new LeaderBoardService());
//
//
//    @PostMapping("/{userId}/buy")
//    public ResponseEntity<?> buy(@PathVariable String userId, @RequestBody TradeRequest req) {
//        try {
//            tradingService.buy(UUID.fromString(userId), req.assetId, req.name, req.quantity, req.price);
//            return ResponseEntity.ok(Map.of("status", "bought"));
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
//        }
//    }
//
//
//    @PostMapping("/{userId}/sell")
//    public ResponseEntity<?> sell(@PathVariable String userId, @RequestBody TradeRequest req) {
//        try {
//            tradingService.sell(UUID.fromString(userId), req.assetId, req.quantity, req.price);
//            return ResponseEntity.ok(Map.of("status", "sold"));
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
//        }
//    }
//
//
//    @GetMapping("/{userId}/stats")
//    public ResponseEntity<?> stats(@PathVariable String userId) {
//        System.out.println("I got here");
//        Map<String, Object> s = tradingService.getUserStats(UUID.fromString(userId));
//        return s == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
//    }
//}

package com.trove_finance.Controllers;

import com.trove_finance.Dtos.TradeRequest;
import com.trove_finance.Services.TradingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/trades")
public class TradingController {

    private final TradingService tradingService;

    // Let Spring inject TradingService (which in turn gets UserService injected)
    public TradingController(TradingService tradingService) {
        this.tradingService = tradingService;
    }

    @PostMapping("/{userId}/buy")
    public ResponseEntity<?> buy(@PathVariable String userId, @RequestBody TradeRequest req) {
        try {
            tradingService.buy(UUID.fromString(userId), req.assetId, req.name, req.quantity, req.price);
            return ResponseEntity.ok(Map.of("status", "bought"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{userId}/sell")
    public ResponseEntity<?> sell(@PathVariable String userId, @RequestBody TradeRequest req) {
        try {
            tradingService.sell(UUID.fromString(userId), req.assetId, req.quantity, req.price);
            return ResponseEntity.ok(Map.of("status", "sold"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{userId}/stats")
    public ResponseEntity<?> stats(@PathVariable String userId) {
        Map<String, Object> s = tradingService.getUserStats(UUID.fromString(userId));
        return s == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    @GetMapping("/leaderboard/top/{n}")
    public ResponseEntity<?> topN(@PathVariable int n) {
        return ResponseEntity.ok(tradingService.topNLeaderboard(n));
    }
}
