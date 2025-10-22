package com.bmislol.uptime_monitor.log;

import java.time.LocalDateTime;
import com.bmislol.uptime_monitor.endpoint.MonitoredEndpoint;
import jakarta.persistence.*;

@Entity
@Table(name = "status_log")
public class StatusLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long id;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    @Column(name = "http_status_code")
    private int httpStatusCode;

    @Column(name = "response_time_ms")
    private int responseTimeMs;

    @Column(name = "is_up")
    private boolean isUp;

    @ManyToOne
    @JoinColumn(name = "endpoint_id_fk")
    private MonitoredEndpoint endpoint;

    // --- Constructors ---
    public StatusLog() {}

    // --- Getters and Setter ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }

    public void setHttpStatusCode(int httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    public int getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(int responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public boolean isUp() {
        return isUp;
    }

    public void setUp(boolean up) {
        isUp = up;
    }

    public MonitoredEndpoint getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(MonitoredEndpoint endpoint) {
        this.endpoint = endpoint;
    }
}