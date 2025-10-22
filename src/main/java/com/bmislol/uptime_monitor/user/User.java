package com.bmislol.uptime_monitor.user;

import java.util.Set;
import com.bmislol.uptime_monitor.endpoint.MonitoredEndpoint;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User{

    // fields for the user
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username")
    private String username;

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private Set<MonitoredEndpoint> endpoints;

    //constructors
    public User() {}

    // --- Getters and Setters ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Set<MonitoredEndpoint> getEndpoints() {
        return endpoints;
    }

    public void setEndpoints(Set<MonitoredEndpoint> endpoints) {
        this.endpoints = endpoints;
    }
}