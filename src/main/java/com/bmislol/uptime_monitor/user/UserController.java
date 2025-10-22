package com.bmislol.uptime_monitor.user;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.bmislol.uptime_monitor.endpoint.MonitoredEndpoint;
import com.bmislol.uptime_monitor.endpoint.MonitoredEndpointRepository;

@RestController
@RequestMapping("/api/users") // base path for all related user apis
public class UserController{
    // inject both repos so we can use them
    private final UserRepository userRepository;
    private final MonitoredEndpointRepository endpointRepository;

    public UserController(UserRepository userRepository, MonitoredEndpointRepository endpointRepository){
        this.userRepository = userRepository;
        this.endpointRepository = endpointRepository;
    }

    // API endpoint for add user (api/users)
    @PostMapping
    public User createUser(@RequestBody User user){
        return userRepository.save(user);
    }

    // API endpoint for adding endpoints (api/users/{userId}/endpoints)
    @PostMapping("/{userId}/endpoints")
    public MonitoredEndpoint createEndpointForUser(@PathVariable Long userId, @RequestBody MonitoredEndpoint endpoint){
        // find the user from the url
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // set the user and creation time 
        endpoint.setUser(user);
        endpoint.setCreatedAt(LocalDateTime.now());

        // save the new endpoint
        return endpointRepository.save(endpoint);
    }

    // API endpoint for select user
    @GetMapping
    public List<User> getAllUsers(){
        return userRepository.findAll(); // will return a list of users without there endpoints (@JsonIgnore)
    }

    // API endpoint for checking status view
    @GetMapping("/{userId}/endpoints")
    public List<MonitoredEndpoint> getEndpointsForUSer(@PathVariable Long userId){
        return endpointRepository.findByUserId(userId);
    }
}