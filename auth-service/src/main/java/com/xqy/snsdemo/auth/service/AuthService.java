package com.xqy.snsdemo.auth.service;

import com.xqy.snsdemo.auth.util.*;
import com.xqy.snsdemo.auth.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private JwtUtil jwtUtil;

    // 简化：此处仅模拟认证；真实场景请校验 DB / OAuth / 第三方登录
    public String authenticate(String username, String password) {
        // return a stable user id for demo
        return "u_" + username;
    }

    public String generateJwt(String userId) {
        return jwtUtil.generateToken(userId);
    }

    public String parseJwt(String token) {
        return jwtUtil.parseToken(token);
    }

    /*
    @Value("${jwt.secret:verySecret}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400}")
    private long expiration;

    public String authenticate(String username, String password){
        // TODO: real auth (DB). For now return a fake id
        return "uid-" + username;
    }

    public String generateJwt(String userId){
        Date now = new Date();
        Date exp = new Date(now.getTime() + expiration * 1000);
        return Jwts.builder().setSubject(userId).setIssuedAt(now).setExpiration(exp)
                .signWith(SignatureAlgorithm.HS256, jwtSecret.getBytes()).compact();
    }

    public String parseJwt(String token){
        try{
            Claims claims = Jwts.parser().setSigningKey(jwtSecret.getBytes()).parseClaimsJws(token).getBody();
            return claims.getSubject();
        }catch(Exception e){ return null; }
    }
*/
}
