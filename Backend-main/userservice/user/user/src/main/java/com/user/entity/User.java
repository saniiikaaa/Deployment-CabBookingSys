package com.user.entity;

import com.user.model.Role;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    private String password;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "car_name")
    private String carName;

    @Column(name = "location")
    private String location;

    // --------- ROLES (Simple Version) ------------
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();


    // ---------- Constructors ----------
    public User() {}

    // ---------- Getters ----------
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getCarName() { return carName; }
    public String getLocation() { return location; }
    public Set<Role> getRoles() { return roles; }

    // ---------- Setters ----------
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setCarName(String carName) { this.carName = carName; }
    public void setLocation(String location) { this.location = location; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    // -------- Helper Methods --------
    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }
}