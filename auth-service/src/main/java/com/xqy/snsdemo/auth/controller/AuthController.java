package com.xqy.snsdemo.auth.controller;

import com.xqy.snsdemo.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req){
        String userId = authService.authenticate(req.username, req.password);
        String token = authService.generateJwt(userId);
        return ResponseEntity.ok(new LoginResp(token, userId));
    }

    static class LoginReq {
        public String username;
        public String password;
    }

    static class LoginResp {
        public String token;
        public String userId;
        public LoginResp(String t,String u){
            token=t;
            userId=u;
        }
    }

}
