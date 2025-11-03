package com.trove_finance.Services;

import com.trove_finance.Models.UserModel;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaderBoardService {
    public synchronized void updateRanks(Collection<UserModel> users) {
        List<UserModel> sorted = users.stream()
                .sorted(Comparator.comparingInt(UserModel::getGemCount).reversed()
                        .thenComparing(UserModel::getUsername))
                .collect(Collectors.toList());


        int itemsSeen = 0;
        int prevGem = Integer.MIN_VALUE;
        int prevRank = 0;
        for (UserModel u : sorted) {
            itemsSeen++;
            int g = u.getGemCount();
            if (g == prevGem) {
                u.setRank(prevRank);
            } else {
                u.setRank(itemsSeen);
                prevRank = itemsSeen;
                prevGem = g;
            }
        }
    }


    public synchronized List<UserModel> topN(Collection<UserModel> users, int n) {
        return users.stream()
                .sorted(Comparator.comparingInt(UserModel::getGemCount).reversed()
                        .thenComparing(UserModel::getUsername))
                .limit(n)
                .collect(Collectors.toList());
    }
}
