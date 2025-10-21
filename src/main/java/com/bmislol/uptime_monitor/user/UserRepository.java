package com.bmislol.uptime_monitor.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // this container may or may not hold a value

// we extend JpaRepository, telling it to manage the User entity which has a primary key of type Long.
public interface UserRepository extends JpaRepository<User, Long>{

    // this will automatically create the SQL query: (SELECT * FROM users WHERE username = ?)"
    Optional<User> findByUsername(String username);
}