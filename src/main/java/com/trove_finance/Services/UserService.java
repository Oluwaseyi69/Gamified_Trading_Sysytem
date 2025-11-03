package com.trove_finance.Services;

import com.trove_finance.Models.UserModel;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {
    private final Map<UUID, UserModel> usersById = new ConcurrentHashMap<>();


//    public UserModel createUser(String username, double initialCash) {
//        UserModel u = new UserModel(username, initialCash);
//        usersById.put(u.getUserId(), u);
//        return u;
//    }

    public UserModel createUser(String username, double initialCash) {
        UserModel u = new UserModel(username, initialCash);
        usersById.put(u.getUserId(), u);
        // simple log to help debug in-memory state
        System.out.println("[USER-SVC] createUser -> id=" + u.getUserId() + " username=" + username + " mapSize=" + usersById.size());
        return u;
    }


//    public UserModel getUser(UUID id) { return usersById.get(id); }
//    public Collection<UserModel> allUsers() { return usersById.values(); }

    public UserModel getUser(UUID id) {
        UserModel u = usersById.get(id);
        System.out.println("[USER-SVC] getUser -> id=" + id + " found=" + (u != null) + " mapSize=" + usersById.size());
        return u;
    }

    public Collection<UserModel> allUsers() {
        return usersById.values();
    }
}
