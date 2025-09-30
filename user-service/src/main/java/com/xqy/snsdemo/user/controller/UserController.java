package com.xqy.snsdemo.user.controller;

import com.xqy.snsdemo.user.repo.UserRepository;
import com.xqy.snsdemo.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserRepository repo;

    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable Long id){
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/")
    public ResponseEntity<User> create(@RequestBody User u){
        return ResponseEntity.ok(repo.save(u));
    }

}
