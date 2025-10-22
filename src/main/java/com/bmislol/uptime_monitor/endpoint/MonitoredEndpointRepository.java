package com.bmislol.uptime_monitor.endpoint;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// we extend JpaRepository, telling it to manage the Endpoint entity which has a primary key of type Long.
public interface MonitoredEndpointRepository extends JpaRepository<MonitoredEndpoint, Long>{
    // By default, this already gives us:
    // - save(endpoint) -> INSERT or UPDATE
    // - findAll() -> SELECT *
    // - findById(id) -> SELECT * WHERE id = ?
    // - deleteById(id) -> DELETE WHERE id = ?
    // ...and many more

    List<MonitoredEndpoint> findByUserId(long userId);
}