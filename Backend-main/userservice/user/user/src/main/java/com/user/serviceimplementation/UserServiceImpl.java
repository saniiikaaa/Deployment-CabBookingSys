package com.user.serviceimplementation;

import com.user.client.CabBookingServiceClient;
import com.user.dto.UserRegisteredEvent;
import com.user.entity.User;
import com.user.kafka.KafkaProducerService;
import com.user.model.Role;
import com.user.repository.UserRepository;
import com.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KafkaProducerService kafkaProducerService;
    private final CabBookingServiceClient cabBookingServiceClient;

    // Constructor injection
    public UserServiceImpl(UserRepository userRepository, 
                          KafkaProducerService kafkaProducerService,
                          CabBookingServiceClient cabBookingServiceClient) {
        this.userRepository = userRepository;
        this.kafkaProducerService = kafkaProducerService;
        this.cabBookingServiceClient = cabBookingServiceClient;
    }

    // ---------------- Register ----------------
    @Override
    public User register(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User payload is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Ensure it's treated as a new entity
        user.setId(null);

        // Ensure base role USER is present
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(new HashSet<>(Set.of(Role.USER)));
        } else {
            user.getRoles().add(Role.USER);
        }

        // NOTE: Password is stored as plain text for now (as per your scope).
        User savedUser = userRepository.save(user);
        
        // Publish Kafka event for user registration
        try {
            UserRegisteredEvent event = new UserRegisteredEvent(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                LocalDateTime.now()
            );
            kafkaProducerService.publishUserRegisteredEvent(event);
        } catch (Exception e) {
            // Log error but don't fail registration
            System.err.println("Failed to publish user registered event: " + e.getMessage());
        }
        
        // Sync driver profile if user has DRIVER role
        if (savedUser.getRoles().contains(Role.DRIVER)) {
            try {
                if (savedUser.getCarName() != null && savedUser.getVehicleNumber() != null) {
                    cabBookingServiceClient.syncDriverProfile(
                        savedUser.getId(),
                        savedUser.getCarName(),
                        savedUser.getVehicleNumber()
                    );
                }
            } catch (Exception e) {
                // Log error but don't fail registration
                System.err.println("Failed to sync driver profile for user " + savedUser.getId() + ": " + e.getMessage());
            }
        }
        
        return savedUser;
    }

    // ---------------- Login ----------------
    @Override
    @Transactional(readOnly = true)
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }
        return user;
    }

    // ---------------- Get by ID ----------------
    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ---------------- Update ----------------
    @Override
    public User updateUser(Long id, User updatedUser) {
        User user = getUserById(id);

        if (updatedUser.getName() != null) {
            user.setName(updatedUser.getName());
        }
        if (updatedUser.getPhone() != null) {
            user.setPhone(updatedUser.getPhone());
        }
        if (updatedUser.getEmail() != null) {
            user.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            user.setPassword(updatedUser.getPassword());
        }

        // Note: Roles are not updated here. Use the role methods below.
        User savedUser = userRepository.save(user);
        
        // Sync driver profile if user has DRIVER role and car details changed
        if (savedUser.getRoles().contains(Role.DRIVER)) {
            try {
                if (savedUser.getCarName() != null && savedUser.getVehicleNumber() != null) {
                    cabBookingServiceClient.syncDriverProfile(
                        savedUser.getId(),
                        savedUser.getCarName(),
                        savedUser.getVehicleNumber()
                    );
                }
            } catch (Exception e) {
                // Log error but don't fail update
                System.err.println("Failed to sync driver profile for user " + savedUser.getId() + ": " + e.getMessage());
            }
        }
        
        return savedUser;
    }

    // ---------------- Roles: add ----------------
    @Override
    public User addRole(Long userId, Role role) {
        if (userId == null) throw new IllegalArgumentException("User id is required");
        if (role == null) throw new IllegalArgumentException("Role is required");

        User user = getUserById(userId);
        user.addRole(role);
        // Always ensure USER exists
        user.addRole(Role.USER);

        return userRepository.save(user);
    }

    // ---------------- Roles: remove ----------------
    @Override
    public User removeRole(Long userId, Role role) {
        if (userId == null) throw new IllegalArgumentException("User id is required");
        if (role == null) throw new IllegalArgumentException("Role is required");

        User user = getUserById(userId);
        user.removeRole(role);

        // Ensure USER role remains
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.addRole(Role.USER);
        } else if (!user.getRoles().contains(Role.USER)) {
            user.addRole(Role.USER);
        }

        return userRepository.save(user);
    }

    // ---------------- Roles: set (replace all) ----------------
    @Override
    public User setRoles(Long userId, Set<Role> roles) {
        if (userId == null) throw new IllegalArgumentException("User id is required");

        User user = getUserById(userId);

        Set<Role> updated = (roles == null) ? new HashSet<>() : new HashSet<>(roles);
        // Always include USER
        updated.add(Role.USER);

        user.setRoles(updated);
        return userRepository.save(user);
    }

    // ---------------- Roles: list users by role ----------------
    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(Role role) {
        if (role == null) throw new IllegalArgumentException("Role is required");
        // Preferred: use repository query (add method below)
        return userRepository.findAllByRole(role);
        // If you don't want a query right now, you can fallback to:
        // return userRepository.findAll().stream()
        //        .filter(u -> u.getRoles() != null && u.getRoles().contains(role))
        //        .toList();
    }
}