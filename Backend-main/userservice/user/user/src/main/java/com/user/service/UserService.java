package com.user.service;

import com.user.entity.User;
import com.user.model.Role;

import java.util.List;
import java.util.Set;

public interface UserService {

    // Existing
    User register(User user);

    User login(String email, String password);

    User getUserById(Long id);

    User updateUser(Long id, User user);

    // --- Roles management ---
    User addRole(Long userId, Role role);

    User removeRole(Long userId, Role role);

    User setRoles(Long userId, Set<Role> roles);

    List<User> getUsersByRole(Role role);
}