package com.trove_finance.Controllers;

import com.trove_finance.Models.UserModel;
import com.trove_finance.Services.LeaderBoardService;
import com.trove_finance.Services.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderBoardController {

    private final UserService userService = new UserService();
    private final LeaderBoardService leaderboardService = new LeaderBoardService();


    @GetMapping
    public List<UserModel> topN(@RequestParam(defaultValue = "10") int n) {
        return leaderboardService.topN(userService.allUsers(), n);
    }
}
