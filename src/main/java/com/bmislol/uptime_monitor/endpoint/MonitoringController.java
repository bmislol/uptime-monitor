package com.bmislol.uptime_monitor.endpoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bmislol.uptime_monitor.user.User;
import com.bmislol.uptime_monitor.user.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/endpoints")
public class MonitoringController{


    // --- DEPENDANCY INJECTION ---
    private final MonitoredEndpointRepository endpointRepository;
    private final UserRepository userRepository;

    // special constructor for Spring to perform the injection
    public MonitoringController(MonitoredEndpointRepository endpointRepository, UserRepository userRepository){
        this.endpointRepository = endpointRepository;
        this.userRepository = userRepository;
    }

    // GET /api/endpoints - Return the whole list from the database
    @GetMapping
    public List<MonitoredEndpoint> getAllEndpoints(){
        // this queries "SELECT * FROM endpoints"
        return endpointRepository.findAll();
    }

    // POST /api/endoints - Adds a new endpoint to the database
    @PostMapping
    public MonitoredEndpoint createEndpoint(@RequestBody MonitoredEndpoint endpoint){
        // 1. Find the user to associate the endpoint with
        // we'll hardcode the user id as one
        // implement later code to get this dynamaclly from login info
        User user = userRepository.findById(1L).orElseThrow(() -> new RuntimeException("User with ID 1 not found"));

        // 2. set the new fields before saving
        endpoint.setUser(user);
        endpoint.setCreatedAt(LocalDateTime.now());

        // 3. save the endpoint to the database
        // this runs the insert query andthe db generates the id.
        return endpointRepository.save(endpoint);
    }

    // DELETE /api/endoints/{id} - Removes an endpoint from thew database
    @DeleteMapping("/{id}")
    public ResponseEntity deleteEndpoint(@PathVariable Long id){
        if(!endpointRepository.existsById(id)){
            // if not return a 404 error
            return ResponseEntity.notFound().build();
        }

        // if it exists delete it, this will run "DELETE WHERE id = ?" query
        endpointRepository.deleteById(id);

        // return a "200 OK" response with no content
        return ResponseEntity.ok().build();
    }
}