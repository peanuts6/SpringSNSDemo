package com.xqy.snsdemo.user.repo;

import com.xqy.snsdemo.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository  extends JpaRepository<User, Long>  {
    User findByUsername(String username);
}
