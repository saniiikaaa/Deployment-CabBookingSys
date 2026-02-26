package com.user.repository;

import com.user.entity.User;
import com.user.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.*;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Fetch all users who have a particular role (ADMIN, DRIVER, USER)
    @Query("select u from User u join u.roles r where r = :role")
    List<User> findAllByRole(Role role);
}