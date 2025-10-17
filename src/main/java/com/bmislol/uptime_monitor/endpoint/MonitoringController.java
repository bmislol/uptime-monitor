package com.bmislol.uptime_monitor.endpoint;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/endpoints")
public class MonitoringController{
    // for now, we'll store data in a list in memory (will implement db later).
    private final List<MonitoredEndpoint> endpoints = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(); // this will generate new ids guaranteeing the race condition never happening

    // GET /api/endpoints - Return the whole list
    @GetMapping
    public List<MonitoredEndpoint> getAllEndpoints(){
        return endpoints;
    }

    // POST /api/endoints - Adds a new endpoint
    @PostMapping
    public MonitoredEndpoint createEndpoint(@RequestBody MonitoredEndpoint endpoint){
        // Assign a unique ID before saving
        endpoint.setId(counter.incrementAndGet());
        endpoints.add(endpoint);
        return endpoint;
    }

    // DELETE /api/endoints/{id} - Removes an endpoint
    @DeleteMapping("/{id}")
    public void deleteEndpoint(@PathVariable Long id){
        endpoints.removeIf(endpoint -> endpoint.getId().equals(id));
    }
}