package com.xqy.snsdemo.user.entity;

import jakarta.persistence.*;
//import org.hibernate.annotations.Table;
//import org.springframework.data.annotation.Id;

@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String avatar;
    private String bio;

    // getters/setters
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getUsername(){return username;} public void setUsername(String u){username=u;}
    public String getAvatar(){return avatar;} public void setAvatar(String a){avatar=a;}
    public String getBio(){return bio;} public void setBio(String b){bio=b;}
}
