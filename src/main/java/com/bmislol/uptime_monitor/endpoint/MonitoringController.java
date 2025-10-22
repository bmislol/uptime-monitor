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

    // special constructor for Spring to perform the injection
    public MonitoringController(MonitoredEndpointRepository endpointRepository){
        this.endpointRepository = endpointRepository;
    }

    // GET /api/endpoints - Return the whole list from the database
    @GetMapping
    public List<MonitoredEndpoint> getAllEndpoints(){
        // this queries "SELECT * FROM endpoints"
        return endpointRepository.findAll();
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