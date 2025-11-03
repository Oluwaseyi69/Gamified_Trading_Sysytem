//package com.trove_finance.Controllers;
//
//import com.trove_finance.Dtos.CreateUserRequest;
//import com.trove_finance.Models.UserModel;
//import com.trove_finance.Services.UserService;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//@RestController
//@RequestMapping("/api/users")
//public class UserController {
//    public UserController(UserService userService) { this.userService = userService; }
//
//
//    @PostMapping("/create-user")
//    public ResponseEntity<UserModel> createUser(@RequestBody CreateUserRequest req) {
//        if (req.username == null || req.username.isBlank()) return ResponseEntity.badRequest().build();
//        UserModel u = userService.createUser(req.username, req.initialCash);
//        return ResponseEntity.ok(u);
//    }
//
//
//    @GetMapping("/{id}")
//    public ResponseEntity<UserService> getUser(@PathVariable String id) {
//        UserService u = userService.getUser(UUID.fromString(id));
//        return u == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(u);
//    }
//
//
//    // Expose userService for other controllers/tests by a getter
//    public UserService getUserService() { return userService; }
//}


package com.trove_finance.Controllers;

import com.trove_finance.Dtos.CreateUserRequest;
import com.trove_finance.Models.UserModel;
import com.trove_finance.Services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor injection (Spring will inject the @Service bean)
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Create user -> POST /api/users
    @PostMapping("/create-user")
    public ResponseEntity<UserModel> createUser(@RequestBody CreateUserRequest req) {
        if (req == null || req.username == null || req.username.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        UserModel u = userService.createUser(req.username, req.initialCash);
        return ResponseEntity.ok(u);
    }

    // List all users (dev helper) -> GET /api/users
    @GetMapping
    public ResponseEntity<Collection<UserModel>> listUsers() {
        return ResponseEntity.ok(userService.allUsers());
    }

    // Get user by id -> GET /api/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<UserModel> getUser(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            UserModel user = userService.getUser(uuid);
            return user == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(user);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build(); // invalid UUID format
        }
    }

    // If you need to expose for tests only
    public UserService getUserService() {
        return userService;
    }
}
