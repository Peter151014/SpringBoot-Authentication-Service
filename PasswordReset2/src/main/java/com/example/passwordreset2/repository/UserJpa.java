package com.example.passwordreset2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.passwordreset2.model.User;

public interface UserJpa extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

}
