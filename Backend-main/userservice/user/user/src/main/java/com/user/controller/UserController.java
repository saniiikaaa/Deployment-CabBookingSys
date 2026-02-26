package com.user.controller;

import com.user.dto.RoleChangeRequest;
import com.user.dto.RoleUpdateRequest;
import com.user.dto.UserLoginRequest;
import com.user.dto.UserRegisterRequest;
import com.user.dto.UserResponse;
import com.user.dto.UserUpdateRequest;
import com.user.dto.LoginResponse;
import com.user.entity.User;
import com.user.model.Role;
import com.user.service.UserService;
import com.user.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Uncomment if you’re calling from a different origin during development
// @CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // ===================== AUTH & PROFILE =====================

    // Register (JSON body) -> returns safe response
    @PostMapping("/register")
    public UserResponse register(@RequestBody UserRegisterRequest req) {
        User toSave = new User();
        toSave.setName(req.getName());
        toSave.setEmail(req.getEmail());
        toSave.setPhone(req.getPhone());
        toSave.setPassword(req.getPassword());
        toSave.setVehicleNumber(req.getVehicleNumber());
        toSave.setCarName(req.getCarName());
        toSave.setLocation(req.getLocation());
        if (req.getRoles() != null) {
            toSave.setRoles(req.getRoles()); // service will still ensure USER role
        }

        User saved = userService.register(toSave);
        return toResponse(saved);
    }

    // Login (JSON body) -> returns safe response with JWT token
    @PostMapping("/login")
    public LoginResponse login(@RequestBody UserLoginRequest req) {
        User loggedIn = userService.login(req.getEmail(), req.getPassword());

        // Generate JWT token
        String token = jwtUtil.generateToken(loggedIn.getEmail(), loggedIn.getId(), loggedIn.getName());

        return new LoginResponse(
            loggedIn.getId(),
            loggedIn.getName(),
            loggedIn.getEmail(),
            loggedIn.getPhone(),
            loggedIn.getRoles(),
            token
        );
    }

    // Get profile by id
    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return toResponse(userService.getUserById(id));
    }

    // Update profile (partial update)
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @RequestBody UserUpdateRequest req) {
        // Fetch existing, apply patch, then reuse your service update
        User existing = userService.getUserById(id);

        if (req.getName() != null) existing.setName(req.getName());
        if (req.getPhone() != null) existing.setPhone(req.getPhone());
        if (req.getEmail() != null) existing.setEmail(req.getEmail());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            existing.setPassword(req.getPassword());
        }

        User updated = userService.updateUser(id, existing);
        return toResponse(updated);
    }

    // ===================== ROLE MANAGEMENT =====================

    // Add a single role to a user (e.g., ADMIN or DRIVER). Service ensures USER is always present.
    @PostMapping("/{id}/roles/add")
    public UserResponse addRole(@PathVariable Long id, @RequestBody RoleChangeRequest req) {
        User updated = userService.addRole(id, req.getRole());
        return toResponse(updated);
    }

    // Remove a single role from a user. Service ensures USER remains present.
    @PostMapping("/{id}/roles/remove")
    public UserResponse removeRole(@PathVariable Long id, @RequestBody RoleChangeRequest req) {
        User updated = userService.removeRole(id, req.getRole());
        return toResponse(updated);
    }

    // Replace all roles for a user (service will ensure USER is included)
    @PutMapping("/{id}/roles")
    public UserResponse setRoles(@PathVariable Long id, @RequestBody RoleUpdateRequest req) {
        Set<Role> roles = req.getRoles();
        User updated = userService.setRoles(id, roles);
        return toResponse(updated);
    }

    // List users by a given role (ADMIN / DRIVER / USER)
    @GetMapping("/role/{role}")
    public List<UserResponse> getUsersByRole(@PathVariable Role role) {
        return userService.getUsersByRole(role).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ===================== MAPPING HELPERS =====================

    private UserResponse toResponse(User u) {
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setName(u.getName());
        r.setEmail(u.getEmail());
        r.setPhone(u.getPhone());
        r.setRoles(u.getRoles());
        return r;
    }
}
