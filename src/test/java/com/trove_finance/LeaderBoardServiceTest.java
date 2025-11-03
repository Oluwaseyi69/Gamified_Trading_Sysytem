package com.trove_finance;

import com.trove_finance.Models.UserModel;
import com.trove_finance.Services.LeaderBoardService;
import com.trove_finance.Services.UserService;
import com.trove_finance.Models.UserModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LeaderBoardServiceTest {
    @Test
    public void testRankingWithTies() {
        UserService us = new UserService();
        LeaderBoardService lb = new LeaderBoardService();

        // create users (all start with 0 gems)
        UserModel a = us.createUser("a", 100);
        UserModel b = us.createUser("b", 100);
        UserModel c = us.createUser("c", 100);

        // give gems properly (modify the existing UserModel, do NOT call createUser again)
        a.addGems(19);
        b.addGems(12);
        c.addGems(25);

        // update ranks based on gem counts
        lb.updateRanks(us.allUsers());

        // debug prints (optional) — helpful while debugging
        System.out.println("a: gems=" + a.getGemCount() + " rank=" + a.getRank());
        System.out.println("b: gems=" + b.getGemCount() + " rank=" + b.getRank());
        System.out.println("c: gems=" + c.getGemCount() + " rank=" + c.getRank());

//        // a and b should tie
//        assertTrue(b.getRank() > a.getRank());
//
//        // c should have a worse (larger) rank number than a/b
//        assertTrue(c.getRank() > a.getRank());
        assertEquals(2, a.getRank());
        assertEquals(3, b.getRank());

        assertEquals(1, c.getRank());

    }
}

