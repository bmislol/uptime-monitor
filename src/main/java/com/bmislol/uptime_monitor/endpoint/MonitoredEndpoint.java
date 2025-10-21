package com.bmislol.uptime_monitor.endpoint;

import com.bmislol.uptime_monitor.user.*;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "endpoints")
public class MonitoredEndpoint{

    // fields for the webpage to be monitored
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "endpoint_id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "url")
    private String url;

    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_status")
    private String lastStatus;

    @ManyToOne
    @JoinColumn(name = "user_id_fk")
    private User user;

    // constructors
    public MonitoredEndpoint() {}
    
    public MonitoredEndpoint(Long id, String url, String name){
        this.id = id;
        this.url = url;
        this.name = name;
    }

    // --- Getters and Setters ---
    public Long getId(){
        return id;
    }
    
    public String getUrl(){
        return url;
    }

    public String getName(){
        return name;
    }

    public void setId(Long id){
        this.id = id;
    }

    public void setUrl(String url){
        this.url = url;
    }

    public void setName(String name){
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(LocalDateTime lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public void setLastStatus(String lastStatus) {
        this.lastStatus = lastStatus;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}