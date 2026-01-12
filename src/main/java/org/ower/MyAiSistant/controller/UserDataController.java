package org.ower.MyAiSistant.controller;

import org.ower.MyAiSistant.dto.UserDataRequest;
import org.ower.MyAiSistant.model.UserData;
import org.ower.MyAiSistant.service.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*")
public class UserDataController {

    @Autowired
    private UserDataService userDataService;

    @PostMapping
    public ResponseEntity<UserData> createUser(@RequestBody UserDataRequest request) {
        UserData userData = userDataService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userData);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserData> getUserById(@PathVariable Long id) {
        return userDataService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<UserData>> getAllUsers() {
        return ResponseEntity.ok(userDataService.getAllUsers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserData> updateUser(@PathVariable Long id, @RequestBody UserDataRequest request) {
        return userDataService.updateUser(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userDataService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}

