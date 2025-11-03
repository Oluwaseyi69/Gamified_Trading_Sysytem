package com.trove_finance;

import com.trove_finance.Models.UserModel;
import com.trove_finance.Services.LeaderBoardService;
import com.trove_finance.Services.TradingService;
import com.trove_finance.Services.UserService;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TradingServiceTest {
    @Test
    public void testTradeAndGemsMilestone() {
        UserService us = new UserService();
        LeaderBoardService lb = new LeaderBoardService();
        TradingService ts = new TradingService(us, lb);


        UserModel u = us.createUser("tester", 1000);

        for (int i = 0; i < 5; i++) {
            ts.buy(u.getUserId(), "S" + i, "Stock" + i, 1, 100);
        }
        assertTrue(u.getGemCount() >= 5 + 5); // 5 trades + 5 bonus
    }
}
